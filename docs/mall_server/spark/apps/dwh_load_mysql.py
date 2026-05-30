import argparse
import datetime as dt

from pyspark.sql import SparkSession
from pyspark.sql import functions as F


def parse_args():
    parser = argparse.ArgumentParser()
    parser.add_argument("--dt", default="")
    parser.add_argument("--warehouse", default="/opt/spark-data/warehouse")
    parser.add_argument("--mysql-url", default="jdbc:mysql://mysql:3306/mall_dwh?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false")
    parser.add_argument("--mysql-user", default="root")
    parser.add_argument("--mysql-password", default="root")
    parser.add_argument("--session-gap-minutes", type=int, default=30)
    return parser.parse_args()


def normalize_dt(dt_str: str) -> str:
    if dt_str:
        return dt_str
    return dt.datetime.now().strftime("%Y-%m-%d")


def build_spark() -> SparkSession:
    spark = (
        SparkSession.builder.appName("mall-dwh-load-mysql")
        .config("spark.sql.session.timeZone", "Asia/Shanghai")
        .getOrCreate()
    )
    spark.sparkContext.setLogLevel("WARN")
    return spark


def jdbc_writer(df, url, table, user, password, mode="append"):
    (
        df.write.format("jdbc")
        .mode(mode)
        .option("url", url)
        .option("dbtable", table)
        .option("user", user)
        .option("password", password)
        .option("rewriteBatchedStatements", "true")
        .option("batchsize", "2000")
        .save()
    )

def exec_sql(spark: SparkSession, url: str, user: str, password: str, sql: str):
    jvm = spark.sparkContext._gateway.jvm
    jvm.java.lang.Class.forName("com.mysql.cj.jdbc.Driver")
    conn = jvm.java.sql.DriverManager.getConnection(url, user, password)
    try:
        stmt = conn.createStatement()
        try:
            stmt.execute(sql)
        finally:
            stmt.close()
    finally:
        conn.close()


def main():
    args = parse_args()
    run_dt = normalize_dt(args.dt)

    spark = build_spark()

    dwd_path = f"{args.warehouse}/dwd_behavior_detail"
    dws_path = f"{args.warehouse}/dws_session_summary"

    dwd_all = spark.read.parquet(dwd_path)
    dws_all = spark.read.parquet(dws_path)

    dwd = dwd_all.filter(F.col("dt") == F.lit(run_dt))
    dws = dws_all.filter(F.col("dt") == F.lit(run_dt))

    visit = (
        dwd.select(
            F.to_date("dt").alias("dt"),
            F.col("eventTime").cast("timestamp").alias("event_time"),
            F.col("eventId").cast("string").alias("event_id"),
            F.col("eventType").cast("string").alias("event_type"),
            F.col("behaviorType").cast("int").alias("behavior_type"),
            F.col("targetId").cast("string").alias("target_id"),
            F.col("url").cast("string").alias("url"),
            F.col("referrer").cast("string").alias("referrer"),
            F.col("sessionId").cast("string").alias("session_id"),
            F.col("sessionId2").cast("string").alias("session_id2"),
            F.col("userKey").cast("string").alias("user_key"),
            F.col("userId").cast("string").alias("user_id"),
            F.col("memberId").cast("long").alias("member_id"),
            F.col("deviceId").cast("string").alias("device_id"),
            F.col("ip").cast("string").alias("ip"),
            F.col("ua").cast("string").alias("ua"),
            F.col("browser").cast("string").alias("browser"),
            F.col("device").cast("string").alias("device"),
            F.col("os").cast("string").alias("os"),
            F.col("channel").cast("string").alias("channel"),
            F.col("campaign").cast("string").alias("campaign"),
            F.col("utmSource").cast("string").alias("utm_source"),
            F.col("utmMedium").cast("string").alias("utm_medium"),
            F.col("utmCampaign").cast("string").alias("utm_campaign"),
            F.col("utmTerm").cast("string").alias("utm_term"),
            F.col("utmContent").cast("string").alias("utm_content"),
        )
        .dropna(subset=["event_id", "event_type", "event_time", "user_key"])
    )

    session_summary = (
        dws.select(
            F.to_date("dt").alias("dt"),
            F.col("userKey").cast("string").alias("user_key"),
            F.col("sessionId2").cast("string").alias("session_id2"),
            F.col("sessionStart").cast("timestamp").alias("session_start"),
            F.col("sessionEnd").cast("timestamp").alias("session_end"),
            F.col("durationSeconds").cast("long").alias("duration_seconds"),
            F.col("eventCount").cast("long").alias("event_count"),
            F.col("pv").cast("long").alias("pv"),
            F.col("ipCount").cast("long").alias("ip_count"),
            F.col("entryUrl").cast("string").alias("entry_url"),
            F.col("exitUrl").cast("string").alias("exit_url"),
            F.col("channel").cast("string").alias("channel"),
            F.col("campaign").cast("string").alias("campaign"),
            F.col("userId").cast("string").alias("user_id"),
            F.col("deviceId").cast("string").alias("device_id"),
        )
        .dropna(subset=["user_key", "session_id2", "session_start", "session_end"])
    )

    pv_base = dwd.filter(F.col("eventType") == F.lit("page_view")).select(
        F.to_date("dt").alias("dt"),
        F.col("hour").cast("int").alias("hour"),
        F.col("url").cast("string").alias("page"),
        F.col("userKey").cast("string").alias("user_key"),
        F.col("ip").cast("string").alias("ip"),
    )

    page_agg = (
        pv_base.groupBy("dt", "hour", "page")
        .agg(
            F.count(F.lit(1)).alias("pv"),
            F.countDistinct("user_key").alias("uv"),
            F.countDistinct("ip").alias("ip"),
        )
        .select("dt", "hour", "page", "pv", "uv", "ip")
    )

    product_pv = dwd.filter(
        F.col("targetId").isNotNull()
        & F.col("eventType").isin(["product_click", "add_to_cart", "buy", "order_create"])
    ).select(
        F.to_date("dt").alias("dt"),
        F.col("hour").cast("int").alias("hour"),
        F.col("targetId").cast("long").alias("product_id"),
        F.col("userKey").cast("string").alias("user_key"),
    )

    product_agg = (
        product_pv.groupBy("dt", "hour", "product_id")
        .agg(
            F.count(F.lit(1)).alias("pv"),
            F.countDistinct("user_key").alias("uv"),
        )
        .select("dt", "hour", "product_id", "pv", "uv")
    )

    conversion_types = ["register", "buy", "order_create"]
    conv = dwd.filter(F.col("eventType").isin(conversion_types)).select(
        F.to_date("dt").alias("dt"),
        F.col("hour").cast("int").alias("hour"),
        F.col("eventType").cast("string").alias("conversion_type"),
        F.col("channel").cast("string").alias("channel"),
        F.col("campaign").cast("string").alias("campaign"),
        F.col("userKey").cast("string").alias("user_key"),
        F.col("eventId").cast("string").alias("event_id"),
    )

    conversion_agg = (
        conv.groupBy("dt", "hour", "conversion_type", "channel", "campaign")
        .agg(
            F.count("event_id").alias("conversions"),
            F.countDistinct("user_key").alias("converted_users"),
        )
        .select("dt", "hour", "conversion_type", "channel", "campaign", "conversions", "converted_users")
    )

    today_dt = F.to_date(F.lit(run_dt))
    start_dt = F.date_sub(today_dt, 29)

    dwd_30 = dwd_all.filter((F.to_date("dt") >= start_dt) & (F.to_date("dt") <= today_dt))
    dws_30 = dws_all.filter((F.to_date("dt") >= start_dt) & (F.to_date("dt") <= today_dt))

    last30 = dwd_30.select(
        F.col("userKey").alias("user_key"),
        F.to_date("dt").alias("dt"),
        F.col("eventType").alias("event_type"),
    )

    daily_uv = last30.select("user_key", "dt").dropDuplicates()
    active_days_30d = daily_uv.groupBy("user_key").agg(F.count("dt").alias("active_days_30d"))

    pv_30d = last30.filter(F.col("event_type") == F.lit("page_view")).groupBy("user_key").agg(F.count(F.lit(1)).alias("pv_30d"))
    sessions_30d = dws_30.select(F.col("userKey").alias("user_key"), F.to_date("dt").alias("dt")).dropDuplicates().groupBy("user_key").agg(F.count(F.lit(1)).alias("sessions_30d"))

    first_last = dwd_all.groupBy("userKey").agg(
        F.min(F.to_date("dt")).alias("first_seen_dt"),
        F.max(F.to_date("dt")).alias("last_seen_dt"),
    ).select(F.col("userKey").alias("user_key"), "first_seen_dt", "last_seen_dt")

    profile = (
        first_last.join(active_days_30d, "user_key", "left")
        .join(pv_30d, "user_key", "left")
        .join(sessions_30d, "user_key", "left")
        .fillna({"active_days_30d": 0, "pv_30d": 0, "sessions_30d": 0})
        .withColumn("dt", today_dt)
        .withColumn(
            "loyalty_score",
            F.least(F.lit(100), (F.col("active_days_30d") * 3 + F.col("sessions_30d") * 2 + (F.col("pv_30d") / 5)).cast("int")),
        )
        .select(
            "dt",
            "user_key",
            "first_seen_dt",
            "last_seen_dt",
            "sessions_30d",
            "pv_30d",
            "active_days_30d",
            "loyalty_score",
        )
    )

    inventory = (
        spark.read.format("jdbc")
        .option("url", "jdbc:mysql://mysql:3306/mall?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false")
        .option("dbtable", "pms_product")
        .option("user", args.mysql_user)
        .option("password", args.mysql_password)
        .load()
        .select(
            today_dt.alias("dt"),
            F.col("id").cast("long").alias("product_id"),
            F.col("stock").cast("int").alias("stock"),
            F.col("publish_status").cast("int").alias("publish_status"),
            F.col("price").cast("decimal(10,2)").alias("price"),
            F.col("update_time").cast("timestamp").alias("updated_at"),
        )
    )

    url = args.mysql_url
    user = args.mysql_user
    pwd = args.mysql_password

    exec_sql(spark, url, user, pwd, f"DELETE FROM dwh_visit_detail WHERE dt = '{run_dt}'")
    exec_sql(spark, url, user, pwd, f"DELETE FROM dwh_session_summary WHERE dt = '{run_dt}'")
    exec_sql(spark, url, user, pwd, f"DELETE FROM dwh_page_agg_hourly WHERE dt = '{run_dt}'")
    exec_sql(spark, url, user, pwd, f"DELETE FROM dwh_product_agg_hourly WHERE dt = '{run_dt}'")
    exec_sql(spark, url, user, pwd, f"DELETE FROM dwh_conversion_agg_hourly WHERE dt = '{run_dt}'")
    exec_sql(spark, url, user, pwd, f"DELETE FROM dwh_user_profile_daily WHERE dt = '{run_dt}'")
    exec_sql(spark, url, user, pwd, f"DELETE FROM dwh_inventory_snapshot WHERE dt = '{run_dt}'")

    jdbc_writer(visit, url, "dwh_visit_detail", user, pwd, mode="append")
    jdbc_writer(session_summary, url, "dwh_session_summary", user, pwd, mode="append")
    jdbc_writer(page_agg, url, "dwh_page_agg_hourly", user, pwd, mode="append")
    jdbc_writer(product_agg, url, "dwh_product_agg_hourly", user, pwd, mode="append")
    jdbc_writer(conversion_agg, url, "dwh_conversion_agg_hourly", user, pwd, mode="append")
    jdbc_writer(profile, url, "dwh_user_profile_daily", user, pwd, mode="append")
    jdbc_writer(inventory, url, "dwh_inventory_snapshot", user, pwd, mode="append")

    print(f"dwh load done dt={run_dt}")


if __name__ == "__main__":
    main()
