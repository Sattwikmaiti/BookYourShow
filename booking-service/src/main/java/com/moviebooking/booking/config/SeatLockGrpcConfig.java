package com.moviebooking.booking.config;

import com.moviebooking.grpc.seatlock.SeatLockServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeatLockGrpcConfig {

    @Value("${seatlock.grpc.host:localhost}")
    private String host;
    @Value("${seatlock.grpc.port:9090}")
    private int port;

    @Bean
    public ManagedChannel seatLockChannel() {
        return NettyChannelBuilder.forAddress(host, port).usePlaintext().build();
    }

    @Bean
    public SeatLockServiceGrpc.SeatLockServiceBlockingStub seatLockStub(ManagedChannel channel) {
        return SeatLockServiceGrpc.newBlockingStub(channel);
    }
}
