package br.com.catalogo.infrastructure.config;

import br.com.catalogo.application.dto.ProdutoResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import java.time.Duration;

@Configuration
@EnableCaching
public class RedisConfig {

    private static final Duration TTL_PADRAO = Duration.ofMinutes(10);

    /**
     * Records são classes finais e não recebem informação de tipo no serializer genérico,
     * por isso o cache de produtos usa um serializer tipado.
     */
    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheCustomizer(ObjectMapper objectMapper) {
        Jackson2JsonRedisSerializer<ProdutoResponse> serializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, ProdutoResponse.class);

        RedisCacheConfiguration produtos = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(TTL_PADRAO)
                .disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(serializer));

        return builder -> builder.withCacheConfiguration("produtos", produtos);
    }
}
