package org.example.mental_health_assistant_server.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import org.example.mental_health_assistant_server.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@Service
public class UploadFileService {
    @Value("${file.upload-dir:./src/main/java/org/example/mental_health_assistant_server/uploads}")
    private String localUploadCoverImageDir;

    public String uploadCover(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传的图片不能为空！");
        }

        String extension = FileUtil.extName(file.getOriginalFilename());
        String fileName = IdUtil.fastSimpleUUID() + "." + extension;
        File coverDir = new File(localUploadCoverImageDir).getAbsoluteFile();
        FileUtil.mkdir(coverDir);

        try {
            File destination = new File(localUploadCoverImageDir, fileName);
            file.transferTo(destination.getAbsoluteFile());
        } catch (IOException error) {
            throw new BusinessException("图片保存失败：" + error);
        }

        String browserUploadsCoverImageDir = "/api/uploads/images/covers/";

        return browserUploadsCoverImageDir + fileName;
    }
}
