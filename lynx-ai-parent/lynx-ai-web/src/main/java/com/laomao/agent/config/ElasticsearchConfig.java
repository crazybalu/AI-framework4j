package com.laomao.agent.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import com.laomao.agent.exception.BusinessException;
import com.laomao.agent.exception.ErrorCode;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import org.apache.http.ssl.SSLContextBuilder;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.SSLContext;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;

/**
 * Elasticsearch配置类
 *
 * <p>配置Elasticsearch 8.x客户端连接，支持HTTP和HTTPS协议</p>
 * <p>ES 8.x默认启用安全模式（HTTPS），本配置支持：</p>
 * <ul>
 *   <li>通过 elasticsearch.protocol 配置协议（http/https）</li>
 *   <li>HTTPS模式下信任自签名证书并跳过主机名验证（适用于开发环境）</li>
 *   <li>基本认证（用户名/密码）</li>
 *   <li>可配置的连接超时和请求超时</li>
 * </ul>
 *
 * @author laomao
 * @time 2025/11/23
 */
@Slf4j
@Configuration
public class ElasticsearchConfig {

    /** ES服务器地址 */
    @Value("${elasticsearch.host}")
    private String host;

    /** ES服务器端口 */
    @Value("${elasticsearch.port}")
    private int port;

    /** ES用户名 */
    @Value("${elasticsearch.username}")
    private String username;

    /** ES密码 */
    @Value("${elasticsearch.password}")
    private String password;

    /** ES连接协议，默认http（ES 8.x默认启用SSL） */
    @Value("${elasticsearch.protocol:http}")
    private String protocol;

    /** 连接超时时间（毫秒），默认5秒 */
    @Value("${elasticsearch.connect-timeout:5000}")
    private int connectTimeout;

    /** 请求超时时间（毫秒），默认60秒 */
    @Value("${elasticsearch.socket-timeout:60000}")
    private int socketTimeout;

    /**
     * 创建信任所有证书的SSLContext（适用于ES自签名证书环境）
     *
     * <p>警告：此方法会跳过证书验证，仅适用于开发环境或内网环境</p>
     *
     * @return 信任所有证书的SSLContext
     */
    private SSLContext createTrustAllSslContext() {
        try {
            return SSLContextBuilder.create()
                .loadTrustMaterial(null, (chain, authType) -> true)
                .build();
        } catch (NoSuchAlgorithmException | KeyStoreException | KeyManagementException e) {
            throw new BusinessException(ErrorCode.ES_QUERY_FAILED, "创建SSL上下文失败", e);
        }
    }

    /**
     * 创建Elasticsearch客户端
     *
     * <p>根据 elasticsearch.protocol 配置自动选择 HTTP 或 HTTPS 连接</p>
     *
     * @return ElasticsearchClient实例
     */
    @Bean
    public ElasticsearchClient elasticsearchClient() {
        try {
            // 创建凭证提供者
            BasicCredentialsProvider credsProv = new BasicCredentialsProvider();
            credsProv.setCredentials(
                AuthScope.ANY,
                new UsernamePasswordCredentials(username, password)
            );

            // 根据协议选择scheme
            String scheme = "https".equalsIgnoreCase(protocol) ? "https" : "http";
            HttpHost httpHost = new HttpHost(host, port, scheme);

            // 创建RestClientBuilder
            RestClientBuilder restClientBuilder = RestClient.builder(httpHost);

            // 配置超时
            restClientBuilder.setRequestConfigCallback(requestConfigBuilder ->
                requestConfigBuilder
                    .setConnectTimeout(connectTimeout)
                    .setSocketTimeout(socketTimeout)
                    .setConnectionRequestTimeout(connectTimeout)
            );

            // 配置HttpClient
            restClientBuilder.setHttpClientConfigCallback(httpClientBuilder -> {
                HttpAsyncClientBuilder builder = httpClientBuilder
                    .setDefaultCredentialsProvider(credsProv);

                // HTTPS模式下配置SSL和主机名验证
                if ("https".equalsIgnoreCase(scheme)) {
                    SSLContext sslContext = createTrustAllSslContext();
                    builder.setSSLContext(sslContext);
                    builder.setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE);
                    log.info("ES客户端启用HTTPS连接（信任自签名证书，跳过主机名验证）");
                }

                return builder;
            });

            // 创建RestClient
            RestClient restClient = restClientBuilder.build();

            // 创建传输层
            ElasticsearchTransport transport = new RestClientTransport(
                restClient,
                new JacksonJsonpMapper()
            );

            // 创建客户端
            ElasticsearchClient client = new ElasticsearchClient(transport);

            // 启动时验证连接
            verifyConnection(client, scheme);

            return client;

        } catch (Exception e) {
            log.error("❌ Elasticsearch客户端初始化失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.ES_QUERY_FAILED, "Elasticsearch客户端初始化失败", e);
        }
    }

    /**
     * 验证ES连接是否可用
     *
     * <p>启动时发送ping请求，确认ES服务可达且认证正确</p>
     *
     * @param client ES客户端
     * @param scheme 连接协议
     */
    private void verifyConnection(ElasticsearchClient client, String scheme) {
        try {
            var response = client.ping();
            if (response.value()) {
                log.info("✅ Elasticsearch连接验证成功, 地址: {}://{}:{}", scheme, host, port);
            } else {
                log.warn("⚠️ Elasticsearch ping返回false, 地址: {}://{}:{}", scheme, host, port);
            }
        } catch (ElasticsearchException e) {
            if (e.status() == 401) {
                log.error("❌ Elasticsearch认证失败，请检查用户名和密码配置");
            } else {
                log.error("❌ Elasticsearch连接验证失败, status={}, message={}", e.status(), e.getMessage());
            }
            throw new BusinessException(ErrorCode.ES_QUERY_FAILED,
                "ES连接验证失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("❌ Elasticsearch连接验证失败: {}，请确认ES服务是否在 {}://{}:{} 上运行",
                e.getMessage(), scheme, host, port);
            throw new BusinessException(ErrorCode.ES_QUERY_FAILED,
                "ES连接验证失败: " + e.getMessage(), e);
        }
    }
}
