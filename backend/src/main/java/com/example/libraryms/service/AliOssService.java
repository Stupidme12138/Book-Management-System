package com.example.libraryms.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.example.libraryms.common.BizException;
import com.example.libraryms.common.ErrorCodes;
import com.example.libraryms.config.AliOssProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

@Service
public class AliOssService {
  private final AliOssProperties props;

  public AliOssService(AliOssProperties props) {
    this.props = props;
  }

  public String uploadBookCover(MultipartFile file) {
    validateConfig();
    validateFile(file);

    String objectName = buildObjectName(file.getOriginalFilename());
    OSS ossClient = new OSSClientBuilder().build(props.getEndpoint(), props.getAccessKeyId(), props.getAccessKeySecret());
    try (InputStream input = file.getInputStream()) {
      ossClient.putObject(props.getBucketName(), objectName, input);
    } catch (IOException ex) {
      throw new BizException(500, "读取上传文件失败");
    } catch (Exception ex) {
      throw new BizException(500, "上传到 OSS 失败，请检查配置与网络");
    } finally {
      ossClient.shutdown();
    }

    return "https://" + props.getBucketName() + "." + props.getEndpoint() + "/" + objectName;
  }

  private void validateConfig() {
    if (isBlank(props.getEndpoint()) || isBlank(props.getAccessKeyId()) || isBlank(props.getAccessKeySecret()) || isBlank(props.getBucketName())) {
      throw new BizException(ErrorCodes.BAD_REQUEST, "OSS 未配置完整，请检查 alioss 配置");
    }
  }

  private void validateFile(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new BizException(ErrorCodes.BAD_REQUEST, "请先选择图片文件");
    }
    String contentType = file.getContentType();
    if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
      throw new BizException(ErrorCodes.BAD_REQUEST, "仅支持图片文件上传");
    }
    long maxSize = 5L * 1024 * 1024;
    if (file.getSize() > maxSize) {
      throw new BizException(ErrorCodes.BAD_REQUEST, "图片大小不能超过 5MB");
    }
  }

  private String buildObjectName(String originalFilename) {
    String ext = "jpg";
    if (originalFilename != null) {
      int dot = originalFilename.lastIndexOf('.');
      if (dot >= 0 && dot < originalFilename.length() - 1) {
        ext = originalFilename.substring(dot + 1).toLowerCase(Locale.ROOT);
      }
    }
    LocalDate date = LocalDate.now();
    return String.format(
        "book-covers/%d/%02d/%02d/%s.%s",
        date.getYear(),
        date.getMonthValue(),
        date.getDayOfMonth(),
        UUID.randomUUID().toString().replace("-", ""),
        ext
    );
  }

  private boolean isBlank(String val) {
    return val == null || val.trim().isEmpty();
  }
}
