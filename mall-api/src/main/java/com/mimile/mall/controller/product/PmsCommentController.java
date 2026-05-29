package com.mimile.mall.controller.product;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.product.PmsComment;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.product.PmsCommentService;
import com.mimile.mall.service.member.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.beans.factory.annotation.Value;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/product/comment")
@Tag(name = "PmsCommentController", description = "商品评价与晒单管理")
@RequiredArgsConstructor
public class PmsCommentController {

    private final PmsCommentService commentService;
    private final UmsMemberService memberService;
    private final MinioClient minioClient;

    @Value("${mall.minio.bucket-name}")
    private String bucketName;

    @Value("${mall.minio.endpoint}")
    private String endpoint;

    @Operation(summary = "添加商品评价 (并赠送积分)")
    @PostMapping("/add")
    public CommonResult<Boolean> add(@RequestBody PmsComment comment,
                                     @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        try {
            commentService.addComment(comment, member.getId());
            return CommonResult.success(true, "评价成功，已赠送积分");
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @Operation(summary = "分页获取某商品的评价列表")
    @GetMapping("/list/{productId}")
    public CommonResult<List<PmsComment>> list(@PathVariable("productId") Long productId,
                                               @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                               @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        List<PmsComment> comments = commentService.listByProduct(productId, pageNum, pageSize);
        return CommonResult.success(comments);
    }

    @Operation(summary = "上传晒单图片")
    @PostMapping("/uploadPic")
    public CommonResult<String> uploadPic(@RequestPart("file") MultipartFile file,
                                          @RequestHeader("Authorization") String token) {
        // 鉴权
        memberService.getCurrentMember(token);
        try {
            String filename = file.getOriginalFilename();
            String extension = filename != null && filename.contains(".") ? filename.substring(filename.lastIndexOf(".")) : ".jpg";
            String objectName = "comment/" + UUID.randomUUID().toString().replace("-", "") + extension;

            InputStream inputStream = file.getInputStream();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            String url = endpoint + "/" + bucketName + "/" + objectName;
            return CommonResult.success(url, "图片上传成功");
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("图片上传失败: " + e.getMessage());
        }
    }
}