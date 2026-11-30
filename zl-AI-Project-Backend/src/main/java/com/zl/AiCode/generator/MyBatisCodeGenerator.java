package com.zl.AiCode.generator;

import cn.hutool.core.lang.Dict;
import cn.hutool.setting.yaml.YamlUtil;
import com.mybatisflex.codegen.Generator;
import com.mybatisflex.codegen.config.GlobalConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * MyBatis-Flex 代码生成器。
 */
public class MyBatisCodeGenerator {

    // 需要生成的表名
    private static final String[] TABLE_NAMES = {"user"};

    // 开发环境配置，从 classpath 加载（即 resources 目录下）
    private static final String CONFIG_PATH = "application-dev.yaml";

    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("^\\$\\{([^:}]+)(?::([^}]*))?}$");

    public static void main(String[] args) {
        // 获取数据源信息
        Dict dict = YamlUtil.loadByPath(CONFIG_PATH);
        Map<String, Object> dataSourceConfig = dict.getByPath("spring.datasource");
        String url = resolvePlaceholder(String.valueOf(dataSourceConfig.get("url")));
        String username = resolvePlaceholder(String.valueOf(dataSourceConfig.get("username")));
        String password = resolvePlaceholder(String.valueOf(dataSourceConfig.get("password")));
        // 配置数据源
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);

        // 创建配置内容
        GlobalConfig globalConfig = createGlobalConfig();

        // 通过 datasource 和 globalConfig 创建代码生成器
        Generator generator = new Generator(dataSource, globalConfig);

        // 生成代码
        generator.generate();
    }

    // 详细配置见：`https://mybatis-flex.com/zh/others/codegen.html`
    public static GlobalConfig createGlobalConfig() {
        // 创建配置内容
        GlobalConfig globalConfig = new GlobalConfig();

        // 设置根包，建议先生成到一个临时目录下，生成代码后，再移动到项目目录下
        globalConfig.getPackageConfig()
                .setBasePackage("com.zl.AiCode.genresult");

        // 设置表前缀和只生成哪些表，setGenerateTable 未配置时，生成所有表
        globalConfig.getStrategyConfig()
                .setGenerateTable(TABLE_NAMES)
                // 设置逻辑删除的默认字段名称
                .setLogicDeleteColumn("isDelete");

        // 设置生成 entity 并启用 Lombok
        globalConfig.enableEntity()
                .setWithLombok(true)
                .setJdkVersion(21);

        // 设置生成 mapper
        globalConfig.enableMapper();
        globalConfig.enableMapperXml();

        // 设置生成 service
        globalConfig.enableService();
        globalConfig.enableServiceImpl();

        // 设置生成 controller
        globalConfig.enableController();

        // 设置生成时间和字符串为空，避免多余的代码改动
        globalConfig.getJavadocConfig()
                .setAuthor("zl")
                .setSince("");
        return globalConfig;
    }

    /**
     * 解析配置中的 ${ENV:默认值} 占位符，优先取 JVM 参数，其次环境变量，最后取默认值。
     */
    private static String resolvePlaceholder(String value) {
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(value.trim());
        if (!matcher.matches()) {
            return value;
        }
        String envValue = System.getProperty(matcher.group(1));
        if (envValue == null || envValue.isBlank()) {
            envValue = System.getenv(matcher.group(1));
        }
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        return matcher.group(2) != null ? matcher.group(2) : value;
    }
}