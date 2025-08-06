
## 使用示例

```java
@Service
public class YourBusinessService {

    @Autowired
    private OssService ossService;

    @Autowired
    private DatePathStrategy datePathStrategy;

    public String uploadAdImage(MultipartFile file) {
        // 上传广告图片，会生成类似 ad/2025/06/08/xxx.jpg 的路径
        return ossService.upload(file, FileType.AD, datePathStrategy);
    }

    public String uploadArticleImage(MultipartFile file) {
        // 上传文章图片，会生成类似 article/2025/06/08/xxx.jpg 的路径
        return ossService.upload(file, FileType.ARTICLE, datePathStrategy);
    }

    public String uploadAvatar(MultipartFile file) {
        // 上传用户头像，会生成类似 avatar/2025/06/08/xxx.jpg 的路径
        return ossService.upload(file, FileType.AVATAR, datePathStrategy);
    }

    // 如果需要自定义路径策略，可以实现 PathStrategy 接口
    public String uploadWithCustomPath(MultipartFile file, FileType fileType) {
        PathStrategy customStrategy = new PathStrategy() {
            @Override
            public String generatePath(String fileName, FileType type) {
                // 自定义路径生成逻辑
                return type.getPath() + "/custom/" + fileName;
            }
        };
        return ossService.upload(file, fileType, customStrategy);
    }
}
```