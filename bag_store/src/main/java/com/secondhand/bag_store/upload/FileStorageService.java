package com.secondhand.bag_store.upload;

import com.secondhand.bag_store.common.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final List<String> ALLOWED_CONTENT_TYPES = List.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024; // 5MB

    private final boolean useArvan;
    private final S3Client s3Client;
    private final String bucket;
    private final String endpoint;
    private final Path uploadDir; // فقط وقتی useArvan=false

    public FileStorageService(
            @Value("${app.upload.use-arvan:false}") boolean useArvan,
            @Value("${arvan.endpoint:https://s3.ir-thr-at1.arvanstorage.ir}") String endpoint,
            // Arvan's own SDK examples use a blank/"default" region for
            // request signing (not a real AWS-style region code) - see
            // https://docs.arvancloud.ir/fa/developer-tools/sdk/object-storage/credentials/
            // Signing with the wrong region string here is the most common
            // cause of "SignatureDoesNotMatch" errors against Arvan.
            @Value("${arvan.region:default}") String region,
            @Value("${arvan.access-key:}") String accessKey,
            @Value("${arvan.secret-key:}") String secretKey,
            @Value("${arvan.bucket:}") String bucket,
            @Value("${app.upload.dir:uploads}") String uploadDirProperty
    ) {
        this.useArvan = useArvan;
        this.endpoint = endpoint;
        this.bucket = bucket;

        if (useArvan) {
            if (accessKey.isBlank() || secretKey.isBlank() || bucket.isBlank()) {
                throw new IllegalStateException(
                        "آروان فعال است ولی access-key / secret-key / bucket تنظیم نشده"
                );
            }

            AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);

            this.s3Client = S3Client.builder()
                    .endpointOverride(URI.create(endpoint))
                    .credentialsProvider(StaticCredentialsProvider.create(credentials))
                    .region(Region.of(region))
                    .serviceConfiguration(S3Configuration.builder()
                            .pathStyleAccessEnabled(true)   // مهم برای سازگاری با آروان
                            .build())
                    .build();

            this.uploadDir = null;
        } else {
            this.s3Client = null;
            this.uploadDir = Paths.get(uploadDirProperty).toAbsolutePath().normalize();
            try {
                Files.createDirectories(this.uploadDir);
            } catch (IOException e) {
                throw new RuntimeException("ایجاد پوشه آپلود با خطا مواجه شد: " + this.uploadDir, e);
            }
        }
    }

    /**
     * عکس را ذخیره می‌کند.
     * اگر آروان فعال باشد → URL کامل عمومی برمی‌گرداند
     * اگر نه → مسیر نسبی /uploads/... برمی‌گرداند (مثل قبل)
     */
    public String store(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("فایل آپلودشده خالی است");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("حجم فایل نباید بیشتر از ۵ مگابایت باشد");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException(
                    "فقط فایل‌های تصویری مجاز هستند (jpeg, png, webp, gif)"
            );
        }

        if (useArvan) {
            return storeOnArvan(file, contentType);
        } else {
            return storeLocally(file);
        }
    }

    private String storeOnArvan(MultipartFile file, String contentType) {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
        }

        // نام تصادفی برای جلوگیری از تداخل و مشکلات امنیتی
        String key = "products/" + UUID.randomUUID() + extension;

        try {
            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .contentType(contentType)
                    .acl(ObjectCannedACL.PUBLIC_READ)   // عکس عمومی باشد تا در سایت نمایش داده شود
                    .build();

            s3Client.putObject(putRequest, RequestBody.fromBytes(file.getBytes()));

            // مهم: باید همون فرمتی باشه که برای آپلود استفاده شد
            // (pathStyleAccessEnabled=true بالاتر) یعنی bucket بعد از
            // دامنه بیاد، نه به‌عنوان ساب‌دامین. فرمت ساب‌دامینی
            // (virtual-hosted-style) روی آروان درست کار نمی‌کنه و
            // همین باعث می‌شد عکس‌ها آپلود بشن ولی باز نشن.
            String publicUrl = endpoint + "/" + bucket + "/" + key;

            return publicUrl;

        } catch (Exception e) {
            throw new RuntimeException("آپلود به ابر آروان با خطا مواجه شد: " + e.getMessage(), e);
        }
    }

    private String storeLocally(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
        }

        String storedFilename = UUID.randomUUID() + extension;
        Path target = uploadDir.resolve(storedFilename).normalize();

        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("ذخیره فایل آپلود شده با خطا مواجه شد", e);
        }

        return "/uploads/" + storedFilename;
    }
}