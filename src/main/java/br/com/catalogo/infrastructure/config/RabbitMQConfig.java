package br.com.catalogo.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_CATALOGO = "catalogo.exchange";

    public static final String FILA_PRODUTO_CRIADO = "produto.criado.v1";
    public static final String FILA_PRECO_ATUALIZADO = "produto.preco-atualizado.v1";

    public static final String ROUTING_KEY_PRODUTO_CRIADO = "produto.evento.criado";
    public static final String ROUTING_KEY_PRECO_ATUALIZADO = "produto.evento.preco-atualizado";

    @Bean
    public TopicExchange exchangeCatalogo() {
        return new TopicExchange(EXCHANGE_CATALOGO);
    }

    @Bean
    public Queue filaProdutoCriado() {
        return QueueBuilder.durable(FILA_PRODUTO_CRIADO).build();
    }

    @Bean
    public Queue filaPrecoAtualizado() {
        return QueueBuilder.durable(FILA_PRECO_ATUALIZADO).build();
    }

    @Bean
    public Binding bindingProdutoCriado(TopicExchange exchangeCatalogo) {
        return BindingBuilder.bind(filaProdutoCriado()).to(exchangeCatalogo).with(ROUTING_KEY_PRODUTO_CRIADO);
    }

    @Bean
    public Binding bindingPrecoAtualizado(TopicExchange exchangeCatalogo) {
        return BindingBuilder.bind(filaPrecoAtualizado()).to(exchangeCatalogo).with(ROUTING_KEY_PRECO_ATUALIZADO);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
