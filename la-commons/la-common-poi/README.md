# la-common-poi 文档操作工具包

## 概述

la-common-poi 是一个 Java 快速开发的文档操作工具包，基于 EasyPoi 和 Apache POI 封装，提供简单、高效的 Excel 导入导出功能。该模块支持注解方式定义 Excel 导出格式，实现灵活的数据转换，统一的样式管理，以及便捷的字典数据处理，大大简化了 Excel 相关操作的开发工作。

## 主要功能

### 1. Excel 导出功能

- 支持多种导出方式（类映射、自定义字段导出）
- 统一的 Excel 样式处理
- 支持表头样式定制
- 支持字典值自动转换
- 支持导出文件名编码处理
- 支持设置标题、sheet 名称等元数据

### 2. Excel 导入功能

- 支持从文件或输入流导入
- 支持指定表头行和标题行
- 灵活的数据校验机制
- 支持字典值自动转换
- 支持自定义导入

### 3. 数据字典转换

- 基于 ExcelDictService 接口实现字典数据转换
- 支持导入导出时字典值和标签的互相转换
- 支持自定义字典数据源

## 核心组件

### 1. 工具类

- **EasyExcelUtil**：Excel 导入导出核心工具类，提供丰富的静态方法
- **ExcelStyleUtil**：Excel 样式定义工具，实现统一的样式管理
- **ExcelTypeEnum**：Excel 文件类型枚举（XLS、XLSX）

### 2. 字典处理

- **ExcelDictHandler**：Excel 字典数据处理器，实现 IExcelDictHandler 接口
- **ExcelDictService**：字典服务接口，定义了字典数据获取方法
- **DefaultPoiConfigure**：默认 POI 配置类，提供基础实现

## 使用示例

### 1. Excel 导出示例

```java
import com.kylin.common.poi.excel.EasyExcelUtil;

@RestController
@RequestMapping("/system/user")
public class UserController {

    /**
     * 导出用户数据
     */
    @GetMapping("/export")
    public void export(HttpServletResponse response) throws IOException {
        // 获取数据
        List<User> list = userService.selectUserList();

        // 导出Excel
        EasyExcelUtil.exportExcel(
            list,                    // 数据列表
            "用户数据",               // 标题
            "用户信息",               // sheet名称
            User.class,              // 映射类
            "用户数据导出",           // 文件名
            response);               // HttpServletResponse
    }
}
```

### 2. 自定义字段导出示例

```java
@GetMapping("/custom/export")
public void customExport(HttpServletResponse response) throws IOException {
    // 创建导出字段
    List<ExcelExportEntity> entityList = new ArrayList<>();
    entityList.add(new ExcelExportEntity("用户编号", "userId"));
    entityList.add(new ExcelExportEntity("用户名称", "userName"));
    entityList.add(new ExcelExportEntity("部门名称", "deptName"));
    entityList.add(new ExcelExportEntity("用户状态", "status", "sys_normal_disable"));

    // 准备数据
    List<Map<String, Object>> dataList = new ArrayList<>();
    // 填充数据...

    // 导出Excel
    EasyExcelUtil.exportCustomizeExcel(
        "自定义导出",               // 文件名
        "用户数据",                // 标题
        "用户信息",                // sheet名称
        entityList,               // 导出字段列表
        dataList,                 // 数据列表
        response);                // HttpServletResponse
}
```

### 3. Excel 导入示例

```java
@PostMapping("/import")
public ResultBean importUser(MultipartFile file) throws IOException {
    // 导入Excel
    List<User> userList = EasyExcelUtil.importExcel(file, User.class);

    // 处理导入数据...
    userService.batchInsertUser(userList);

    return ResultBean.onSuccess();
}
```

### 4. 使用注解定义导出字段

```java
@Data
public class User {

    @Excel(name = "用户编号", width = 15)
    private Long userId;

    @Excel(name = "用户名称", width = 20)
    private String userName;

    @Excel(name = "用户邮箱", width = 30)
    private String email;

    @Excel(name = "创建时间", width = 30, format = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Excel(name = "用户状态", width = 15, replace = {"正常_0", "停用_1"})
    private String status;

    @Excel(name = "用户类型", width = 15, dict = "sys_user_type")
    private String userType;
}
```

### 5. 自定义字典处理实现

```java
@Service
public class CustomExcelDictServiceImpl implements ExcelDictService {

    @Autowired
    private SysDictTypeService dictTypeService;

    @Override
    public Map<String, Object> toNameMap(String dict) {
        List<SysDictData> dictDataList = dictTypeService.selectDictDataByType(dict);
        Map<String, Object> result = new HashMap<>();
        dictDataList.forEach(data -> {
            result.put(data.getDictValue(), data.getDictLabel());
        });
        return result;
    }

    @Override
    public Map<String, Object> toValueMap(String dict) {
        List<SysDictData> dictDataList = dictTypeService.selectDictDataByType(dict);
        Map<String, Object> result = new HashMap<>();
        dictDataList.forEach(data -> {
            result.put(data.getDictLabel(), data.getDictValue());
        });
        return result;
    }
}
```

## 配置说明

### 1. 依赖引入

在 pom.xml 中引入依赖：

```xml
<dependency>
    <groupId>com.kylin</groupId>
    <artifactId>la-common-poi</artifactId>
</dependency>
```

### 2. 字典处理配置

如需自定义字典处理逻辑，只需实现 ExcelDictService 接口并注册为 Spring Bean 即可：

```java
@Configuration
public class CustomPoiConfiguration {

    @Bean
    public ExcelDictService excelDictService() {
        return new CustomExcelDictServiceImpl();
    }
}
```

## 常见问题

### 1. 导出中文文件名乱码问题

文件名编码已在工具类中处理，使用 URLEncoder.encode 进行编码，支持中文文件名。

### 2. 大数据量导出性能问题

对于大数据量导出，建议使用分页导出或异步导出方式，避免一次性加载过多数据导致内存溢出。

### 3. 自定义样式应用

工具包默认提供了 ExcelStyleUtil 样式实现，如需自定义样式，可以：

- 继承 IExcelExportStyler 接口实现自定义样式
- 在 exportParams 中设置自定义样式类：exportParams.setStyle(CustomStyleClass.class)

## 注意事项

1. 导入时注意 Excel 文件的格式和映射类的字段定义保持一致
2. 日期类型导出需要指定 format 属性，否则可能显示不正确
3. 使用字典转换功能需要实现 ExcelDictService 接口
4. 导出大量数据时注意内存占用，建议分批处理
5. 对于复杂的单元格合并需求，可能需要直接使用底层 POI API

## 扩展建议

1. 可以扩展支持更多文档类型（Word、PDF 等）
2. 可以增加更多数据校验和转换功能
3. 可以添加 Excel 模板导出功能
4. 可以集成更多导出格式（如 CSV、HTML 等）
