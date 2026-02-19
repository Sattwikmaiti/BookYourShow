package com.moviebooking.grpc.seatlock;

import static io.grpc.MethodDescriptor.generateFullMethodName;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;
import io.grpc.stub.ServerCalls;
import io.grpc.stub.StreamObserver;

@javax.annotation.Generated("grpc")
public final class SeatLockServiceGrpc {

    public static final String SERVICE_NAME = "seatlock.SeatLockService";

    public static abstract class SeatLockServiceImplBase implements io.grpc.BindableService {

        public void lockSeats(LockSeatsRequest request, StreamObserver<LockSeatsResponse> responseObserver) {
            ServerCalls.asyncUnimplementedUnaryCall(getLockSeatsMethod(), responseObserver);
        }

        public void unlockSeats(UnlockSeatsRequest request, StreamObserver<UnlockSeatsResponse> responseObserver) {
            ServerCalls.asyncUnimplementedUnaryCall(getUnlockSeatsMethod(), responseObserver);
        }

        public void confirmSeats(ConfirmSeatsRequest request, StreamObserver<ConfirmSeatsResponse> responseObserver) {
            ServerCalls.asyncUnimplementedUnaryCall(getConfirmSeatsMethod(), responseObserver);
        }

        @Override
        public final ServerServiceDefinition bindService() {
            return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
                    .addMethod(getLockSeatsMethod(), io.grpc.stub.ServerCalls.asyncUnaryCall(
                            (LockSeatsRequest req, StreamObserver<LockSeatsResponse> resp) -> lockSeats(req, resp)))
                    .addMethod(getUnlockSeatsMethod(), io.grpc.stub.ServerCalls.asyncUnaryCall(
                            (UnlockSeatsRequest req, StreamObserver<UnlockSeatsResponse> resp) -> unlockSeats(req, resp)))
                    .addMethod(getConfirmSeatsMethod(), io.grpc.stub.ServerCalls.asyncUnaryCall(
                            (ConfirmSeatsRequest req, StreamObserver<ConfirmSeatsResponse> resp) -> confirmSeats(req, resp)))
                    .build();
        }
    }

    private static volatile io.grpc.MethodDescriptor<LockSeatsRequest, LockSeatsResponse> getLockSeatsMethod;
    private static volatile io.grpc.MethodDescriptor<UnlockSeatsRequest, UnlockSeatsResponse> getUnlockSeatsMethod;
    private static volatile io.grpc.MethodDescriptor<ConfirmSeatsRequest, ConfirmSeatsResponse> getConfirmSeatsMethod;

    public static io.grpc.MethodDescriptor<LockSeatsRequest, LockSeatsResponse> getLockSeatsMethod() {
        if (getLockSeatsMethod == null) {
            synchronized (SeatLockServiceGrpc.class) {
                if (getLockSeatsMethod == null) {
                    getLockSeatsMethod = io.grpc.MethodDescriptor.<LockSeatsRequest, LockSeatsResponse>newBuilder()
                            .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                            .setFullMethodName(generateFullMethodName(SERVICE_NAME, "LockSeats"))
                            .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(LockSeatsRequest.getDefaultInstance()))
                            .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(LockSeatsResponse.getDefaultInstance()))
                            .build();
                }
            }
        }
        return getLockSeatsMethod;
    }

    public static io.grpc.MethodDescriptor<UnlockSeatsRequest, UnlockSeatsResponse> getUnlockSeatsMethod() {
        if (getUnlockSeatsMethod == null) {
            synchronized (SeatLockServiceGrpc.class) {
                if (getUnlockSeatsMethod == null) {
                    getUnlockSeatsMethod = io.grpc.MethodDescriptor.<UnlockSeatsRequest, UnlockSeatsResponse>newBuilder()
                            .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                            .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UnlockSeats"))
                            .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(UnlockSeatsRequest.getDefaultInstance()))
                            .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(UnlockSeatsResponse.getDefaultInstance()))
                            .build();
                }
            }
        }
        return getUnlockSeatsMethod;
    }

    public static io.grpc.MethodDescriptor<ConfirmSeatsRequest, ConfirmSeatsResponse> getConfirmSeatsMethod() {
        if (getConfirmSeatsMethod == null) {
            synchronized (SeatLockServiceGrpc.class) {
                if (getConfirmSeatsMethod == null) {
                    getConfirmSeatsMethod = io.grpc.MethodDescriptor.<ConfirmSeatsRequest, ConfirmSeatsResponse>newBuilder()
                            .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                            .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ConfirmSeats"))
                            .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(ConfirmSeatsRequest.getDefaultInstance()))
                            .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(ConfirmSeatsResponse.getDefaultInstance()))
                            .build();
                }
            }
        }
        return getConfirmSeatsMethod;
    }

    public static io.grpc.ServiceDescriptor getServiceDescriptor() {
        return io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
                .addMethod(getLockSeatsMethod())
                .addMethod(getUnlockSeatsMethod())
                .addMethod(getConfirmSeatsMethod())
                .build();
    }

    public static SeatLockServiceBlockingStub newBlockingStub(io.grpc.Channel channel) {
        return SeatLockServiceBlockingStub.newStub(channel);
    }

    public static final class SeatLockServiceBlockingStub extends io.grpc.stub.AbstractBlockingStub<SeatLockServiceBlockingStub> {
        private SeatLockServiceBlockingStub(io.grpc.Channel channel) {
            super(channel, io.grpc.CallOptions.DEFAULT);
        }
        private SeatLockServiceBlockingStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            super(channel, callOptions);
        }
        @Override
        protected SeatLockServiceBlockingStub build(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new SeatLockServiceBlockingStub(channel, callOptions);
        }
        public static SeatLockServiceBlockingStub newStub(io.grpc.Channel channel) {
            return new SeatLockServiceBlockingStub(channel);
        }
        public LockSeatsResponse lockSeats(LockSeatsRequest request) {
            return io.grpc.stub.ClientCalls.blockingUnaryCall(getChannel(), getLockSeatsMethod(), getCallOptions(), request);
        }
        public UnlockSeatsResponse unlockSeats(UnlockSeatsRequest request) {
            return io.grpc.stub.ClientCalls.blockingUnaryCall(getChannel(), getUnlockSeatsMethod(), getCallOptions(), request);
        }
        public ConfirmSeatsResponse confirmSeats(ConfirmSeatsRequest request) {
            return io.grpc.stub.ClientCalls.blockingUnaryCall(getChannel(), getConfirmSeatsMethod(), getCallOptions(), request);
        }
    }
}
