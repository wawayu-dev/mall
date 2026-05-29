package com.mimile.mall.controller.member;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.member.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;
import java.io.InputStream;


@RestController
@RequestMapping("/member")
@Tag(name = "UmsMemberController", description = "会员登录注册及信息管理")
@RequiredArgsConstructor
public class UmsMemberController {

    private final UmsMemberService memberService;
    private final MinioClient minioClient;

    @Value("${mall.minio.bucket-name}")
    private String bucketName;

    @Value("${mall.minio.endpoint}")
    private String endpoint;

    @Operation(summary = "会员注册")
    @PostMapping("/register")
    public CommonResult<UmsMember> register(@RequestBody UmsMember member) {
        UmsMember registeredMember = memberService.register(member);
        return CommonResult.success(registeredMember, "注册成功");
    }

    @Operation(summary = "匿名购买(手机号快捷注册)")
    @PostMapping("/register/anonymous")
    public CommonResult<UmsMember> registerAnonymous(@RequestParam("phone") String phone) {
        UmsMember member = memberService.registerAnonymous(phone);
        return CommonResult.success(member, "快捷注册成功，请妥善保存您的初始密码");
    }

    @Operation(summary = "会员登录")
    @PostMapping("/login")
    public CommonResult<String> login(@RequestParam("username") String username, @RequestParam("password") String password) {
        String token = memberService.login(username, password);
        return CommonResult.success(token, "登录成功");
    }

    @Operation(summary = "获取当前登录会员信息")
    @GetMapping("/info")
    public CommonResult<UmsMember> getMemberInfo(@RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        return CommonResult.success(member);
    }

    @Operation(summary = "修改会员信息")
    @PutMapping("/update")
    public CommonResult<Boolean> updateMemberInfo(@RequestBody UmsMember member) {
        return CommonResult.success(memberService.updateMemberInfo(member));
    }

    @Operation(summary = "上传会员头像")
    @PostMapping("/avatar")
    public CommonResult<String> uploadAvatar(@RequestPart("file") MultipartFile file) {
        try {
            String filename = file.getOriginalFilename();
            String extension = filename != null && filename.contains(".") ? filename.substring(filename.lastIndexOf(".")) : ".jpg";
            String objectName = "avatar/" + UUID.randomUUID().toString().replace("-", "") + extension;

            InputStream inputStream = file.getInputStream();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            String url = endpoint + "/" + bucketName + "/" + objectName;
            return CommonResult.success(url, "头像上传成功");
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.failed("头像上传失败: " + e.getMessage());
        }
    }
}
