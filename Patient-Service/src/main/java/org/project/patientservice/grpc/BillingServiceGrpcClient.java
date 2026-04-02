package org.project.patientservice.grpc;
import billing.BillingRequest;
import billing.BillingResponse;
import billing.BillingServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import jakarta.annotation.PreDestroy;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class BillingServiceGrpcClient {
    private static final Logger log = LoggerFactory.getLogger(BillingServiceGrpcClient.class);
    private final BillingServiceGrpc.BillingServiceBlockingStub blockingStub;
    private final ManagedChannel channel;

    public BillingServiceGrpcClient(
            @Value("${billing.service.address:billing-service}") String serverAddress,
            @Value("${billing.service.grpc.port:9001}") int serverport

    ) {
        log.info("connecting to billing service GRPC service at {}:{}", serverAddress, serverport);
        channel = ManagedChannelBuilder.forAddress(serverAddress, serverport).usePlaintext().build();

        this.blockingStub = BillingServiceGrpc.newBlockingStub(channel);

    }
    public BillingResponse createBillingAccount(String patientId, String name, String email)
    {
        BillingRequest request = BillingRequest.newBuilder().setPatientId(patientId).setName(name).setEmail(email).build();
        BillingResponse response = blockingStub.createBillingAccount(request);
        //log.info("billing account created successfully vis GRPC: {}", response);

        try {
            log.info("Sending gRPC request for patient: {}", patientId);

            // .withDeadlineAfter returns a NEW stub instance with a fresh 10s timer
            return blockingStub
                    .withDeadlineAfter(10, TimeUnit.SECONDS)
                    .createBillingAccount(request);

        } catch (io.grpc.StatusRuntimeException e) {
            log.error("GRPC Billing Call Failed: {}. Error: {}", e.getStatus().getCode(), e.getMessage());
            throw e; // Rethrow so your GlobalExceptionHandler can catch it
        }

    }
    @PreDestroy
    public void shutdown() throws InterruptedException {
        log.info("Shutting down gRPC channel...");
        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }
}
