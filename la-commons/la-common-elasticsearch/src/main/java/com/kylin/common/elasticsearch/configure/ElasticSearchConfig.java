package com.kylin.common.elasticsearch.configure;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;

/**
 * ElasticSearch 自动配置
 * 4.0：Spring Data Elasticsearch 5.x（Boot3）移除了 RestHighLevelClient/AbstractElasticsearchConfiguration，
 * 改用新的 Elastic Java API Client，通过继承 client.elc.ElasticsearchConfiguration 并只声明连接信息，
 * ElasticsearchClient/ElasticsearchTemplate 等 bean 由父类自动装配，不需要再手动 new。
 *
 * @author wuhao
 * @version 1.0 - 2021-03-10
 */
@Configuration
@EnableConfigurationProperties(ElasticSearchProperties.class)
public class ElasticSearchConfig extends ElasticsearchConfiguration {

    @Autowired
    private ElasticSearchProperties elasticSearchProperties;

    @Override
    public ClientConfiguration clientConfiguration() {
        String endpoint = elasticSearchProperties.getHost() + ":" + elasticSearchProperties.getPort();
        ClientConfiguration.MaybeSecureClientConfigurationBuilder builder =
                ClientConfiguration.builder().connectedTo(endpoint);
        if (elasticSearchProperties.isAuth()) {
            return builder.withBasicAuth(elasticSearchProperties.getUsername(), elasticSearchProperties.getPassword()).build();
        }
        return builder.build();
    }

}
