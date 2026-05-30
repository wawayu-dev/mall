import argparse
import datetime as dt

from pyspark.sql import SparkSession, Window
from pyspark.sql import functions as F


def parse_args():
    parser = argparse.ArgumentParser()
    parser.add_argument("--kafka-bootstrap", default="kafka:9092")
    parser.add_argument("--input-topic", default="mall_behavior_raw")
    parser.add_argument("--output-topic", default="mall_behavior_clean")
    parser.add_argument("--dt", default="")
    parser.add_argument("--session-gap-minutes", type=int, default=30)
    parser.add_argument("--warehouse", default="/opt/spark-data/warehouse")
    parser.add_argument("--write-kafka", default="true")
    return parser.parse_args()


def normalize_dt(dt_str: str) -> str:
    if dt_str:
        return dt_str
    return dt.datetime.now().strftime("%Y-%m-%d")


def build_spark() -> SparkSession:
    spark = (
        SparkSession.builder.appName("mall-behavior-etl-batch")
        .config("spark.sql.session.timeZone", "Asia/Shanghai")
        .config("spark.sql.sources.partitionOverwriteMode", "dynamic")
        .getOrCreate()
    )
    spark.sparkContext.setLogLevel("WARN")
    return spark


def main():
    args = parse_args()
    run_dt = normalize_dt(args.dt)
    write_kafka = str(args.write_kafka).lower() in ("1", "true", "yes", "y")

    spark = build_spark()

    raw = (
        spark.read.format("kafka")
        .option("kafka.bootstrap.servers", args.kafka_bootstrap)
        .option("subscribe", args.input_topic)
        .option("startingOffsets", "earliest")
        .option("endingOffsets", "latest")
        .option("failOnDataLoss", "false")
        .load()
    )

    raw_value = raw.select(F.col("value").cast("string").alias("json_str"))

    def j(field: str):
        return F.get_json_object(F.col("json_str"), f"$.{field}")

    event_id = F.when(F.length(j("eventId")) > 0, j("eventId")).otherwise(F.expr("uuid()"))
    device_id = F.when(F.length(j("deviceId")) > 0, j("deviceId")).otherwise(
        F.when(F.length(j("device_id")) > 0, j("device_id")).otherwise(F.lit("unknown"))
    )
    user_id = F.when(F.length(j("userId")) > 0, j("userId")).otherwise(
        F.when(F.length(j("user_id")) > 0, j("user_id")).otherwise(F.lit(None))
    )

    behavior_type_i = j("behaviorType").cast("int")
    event_type = F.when(F.length(j("eventType")) > 0, j("eventType")).otherwise(
        F.when(behavior_type_i == 1, F.lit("page_view"))
        .when(behavior_type_i == 2, F.lit("product_click"))
        .when(behavior_type_i == 3, F.lit("buy"))
        .when(behavior_type_i == 5, F.lit("add_to_cart"))
        .otherwise(F.lit(""))
    )

    ts_raw = F.coalesce(j("timestamp").cast("long"), j("serverTime").cast("long"), F.lit(0))
    ts_ms = F.when(ts_raw < F.lit(1000000000000), ts_raw * F.lit(1000)).otherwise(ts_raw)
    event_time = F.to_timestamp(F.from_unixtime((ts_ms / 1000).cast("long")))
    dt_col = F.date_format(event_time, "yyyy-MM-dd")
    hour_col = F.date_format(event_time, "HH")

    cleaned_base = (
        raw_value.select(
            event_id.alias("eventId"),
            event_type.alias("eventType"),
            behavior_type_i.alias("behaviorType"),
            j("targetId").cast("string").alias("targetId"),
            j("url").alias("url"),
            j("referrer").alias("referrer"),
            user_id.alias("userId"),
            j("memberId").cast("string").alias("memberId"),
            device_id.alias("deviceId"),
            j("sessionId").alias("sessionId"),
            j("ip").alias("ip"),
            j("ua").alias("ua"),
            j("browser").alias("browser"),
            j("device").alias("device"),
            j("os").alias("os"),
            j("channel").alias("channel"),
            j("campaign").alias("campaign"),
            j("utmSource").alias("utmSource"),
            j("utmMedium").alias("utmMedium"),
            j("utmCampaign").alias("utmCampaign"),
            j("utmTerm").alias("utmTerm"),
            j("utmContent").alias("utmContent"),
            ts_ms.alias("timestampMs"),
            event_time.alias("eventTime"),
            dt_col.alias("dt"),
            hour_col.alias("hour"),
        )
        .withColumn("url", F.when(F.length(F.col("url")) > 0, F.col("url")).otherwise(F.lit("")))
        .withColumn("referrer", F.when(F.col("referrer").isNotNull(), F.col("referrer")).otherwise(F.lit("")))
    )

    total_cnt = cleaned_base.count()

    valid = cleaned_base.filter(
        (F.col("dt") == F.lit(run_dt))
        & (F.length(F.col("eventType")) > 0)
        & (F.length(F.col("eventId")) > 0)
    )

    valid_cnt = valid.count()
    invalid_cnt = total_cnt - valid_cnt

    deduped = valid.dropDuplicates(["eventId"])
    dedup_cnt = deduped.count()
    dup_cnt = valid_cnt - dedup_cnt

    user_key = F.when(F.length(F.col("userId")) > 0, F.col("userId")).otherwise(F.col("deviceId"))
    gap_seconds = int(args.session_gap_minutes) * 60

    w = Window.partitionBy(user_key).orderBy(F.col("eventTime").asc())
    prev_time = F.lag("eventTime", 1).over(w)
    is_new = F.when(prev_time.isNull(), F.lit(1)).otherwise(
        F.when((F.unix_timestamp(F.col("eventTime")) - F.unix_timestamp(prev_time)) > F.lit(gap_seconds), F.lit(1)).otherwise(F.lit(0))
    )
    session_idx = F.sum(is_new).over(w.rowsBetween(Window.unboundedPreceding, Window.currentRow))

    session_w = Window.partitionBy(user_key, session_idx)
    session_start = F.min("eventTime").over(session_w)
    session_id2 = F.concat_ws("_", user_key, F.date_format(session_start, "yyyyMMddHHmmss"))

    dwd = (
        deduped.withColumn("userKey", user_key)
        .withColumn("sessionIndex", session_idx)
        .withColumn("sessionStartTime", session_start)
        .withColumn("sessionId2", session_id2)
    )

    dws = (
        dwd.groupBy("dt", "userKey", "sessionId2")
        .agg(
            F.min("eventTime").alias("sessionStart"),
            F.max("eventTime").alias("sessionEnd"),
            (F.unix_timestamp(F.max("eventTime")) - F.unix_timestamp(F.min("eventTime"))).alias("durationSeconds"),
            F.count(F.lit(1)).alias("eventCount"),
            F.sum(F.when(F.col("eventType") == F.lit("page_view"), F.lit(1)).otherwise(F.lit(0))).alias("pv"),
            F.countDistinct("ip").alias("ipCount"),
            F.expr("min_by(url, eventTime)").alias("entryUrl"),
            F.expr("max_by(url, eventTime)").alias("exitUrl"),
            F.expr("min_by(channel, eventTime)").alias("channel"),
            F.expr("min_by(campaign, eventTime)").alias("campaign"),
            F.expr("min_by(userId, eventTime)").alias("userId"),
            F.expr("min_by(deviceId, eventTime)").alias("deviceId"),
        )
    )

    dwd_path = f"{args.warehouse}/dwd_behavior_detail"
    dws_path = f"{args.warehouse}/dws_session_summary"
    stats_path = f"{args.warehouse}/etl_job_stats"

    (
        dwd.drop("sessionIndex")
        .write.mode("overwrite")
        .partitionBy("dt")
        .parquet(dwd_path)
    )

    (
        dws.write.mode("overwrite")
        .partitionBy("dt")
        .parquet(dws_path)
    )

    stats = spark.createDataFrame(
        [
            (
                run_dt,
                int(total_cnt),
                int(valid_cnt),
                int(invalid_cnt),
                int(dedup_cnt),
                int(dup_cnt),
            )
        ],
        "dt string, totalCount long, validCount long, invalidCount long, dedupCount long, duplicateCount long",
    )

    stats.write.mode("overwrite").partitionBy("dt").json(stats_path)

    if write_kafka:
        kafka_out = dwd.select(
            F.col("userKey").alias("kafkaKey"),
            F.to_json(F.struct([F.col(c) for c in dwd.columns])).alias("kafkaValue"),
        )
        (
            kafka_out.selectExpr("CAST(kafkaKey AS STRING) AS key", "CAST(kafkaValue AS STRING) AS value")
            .write.format("kafka")
            .option("kafka.bootstrap.servers", args.kafka_bootstrap)
            .option("topic", args.output_topic)
            .save()
        )

    print(
        f"dt={run_dt} total={total_cnt} valid={valid_cnt} invalid={invalid_cnt} dedup={dedup_cnt} dup={dup_cnt}"
    )


if __name__ == "__main__":
    main()
