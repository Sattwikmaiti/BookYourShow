package com.moviebooking.seatlock.config;

import com.moviebooking.seatlock.service.SeatLockServiceImpl;
import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcServerRunner {

    private static final Logger log = LoggerFactory.getLogger(GrpcServerRunner.class);

    private final SeatLockServiceImpl seatLockService;

    public GrpcServerRunner(SeatLockServiceImpl seatLockService) {
        this.seatLockService = seatLockService;
    }

    @Value("${grpc.server.port:9090}")
    private int grpcPort;

    @Bean
    public ApplicationRunner grpcServer(Server server) {
        return args -> {
            Thread t = new Thread(() -> {
                try {
                    server.start();
                    server.awaitTermination();
                } catch (Exception e) {
                    log.error("gRPC server error", e);
                }
            }, "grpc-server");
            t.setDaemon(false);
            t.start();
            log.info("gRPC server starting on port {}", grpcPort);
        };
    }

    @Bean(destroyMethod = "shutdown")
    public Server server() {
        return NettyServerBuilder.forPort(grpcPort)
                .addService(seatLockService)
                .build();
    }
}
