package com.moviebooking.seatlock.service;

import com.moviebooking.grpc.seatlock.*;
import io.grpc.stub.StreamObserver;
import com.moviebooking.seatlock.config.RedLockProvider;
import org.redisson.api.RLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class SeatLockServiceImpl extends SeatLockServiceGrpc.SeatLockServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(SeatLockServiceImpl.class);

    private final RedLockProvider redLockProvider;

    public SeatLockServiceImpl(RedLockProvider redLockProvider) {
        this.redLockProvider = redLockProvider;
    }

    @Value("${redisson.lock.default-ttl:900}")
    private int defaultTtlSeconds;

    @Override
    public void lockSeats(LockSeatsRequest request, StreamObserver<LockSeatsResponse> responseObserver) {
        int ttl = request.getTtlSeconds() > 0 ? request.getTtlSeconds() : defaultTtlSeconds;
        List<RLock> locks = new ArrayList<>();
        try {
            for (String seatId : request.getSeatIdsList()) {
                String key = "lock:show:" + request.getShowId() + ":seat:" + seatId;
                RLock lock = redLockProvider.getLock(key);
                boolean acquired = lock.tryLock(2, ttl, TimeUnit.SECONDS);
                if (!acquired) {
                    unlockAll(locks);
                    responseObserver.onNext(LockSeatsResponse.newBuilder()
                            .setSuccess(false)
                            .setMessage("Seat already locked: " + seatId)
                            .build());
                    responseObserver.onCompleted();
                    return;
                }
                locks.add(lock);
            }
            String lockId = UUID.randomUUID().toString();
            responseObserver.onNext(LockSeatsResponse.newBuilder()
                    .setSuccess(true)
                    .setLockId(lockId)
                    .setMessage("Seats locked for " + ttl + " seconds")
                    .build());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            unlockAll(locks);
            responseObserver.onNext(LockSeatsResponse.newBuilder().setSuccess(false).setMessage("Interrupted").build());
        } catch (Exception e) {
            unlockAll(locks);
            log.warn("Lock failed", e);
            responseObserver.onNext(LockSeatsResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage(e.getMessage())
                    .build());
        }
        responseObserver.onCompleted();
    }

    @Override
    public void unlockSeats(UnlockSeatsRequest request, StreamObserver<UnlockSeatsResponse> responseObserver) {
        try {
            for (String seatId : request.getSeatIdsList()) {
                String key = "lock:show:" + request.getShowId() + ":seat:" + seatId;
                redLockProvider.forceUnlockByKey(key);
            }
            responseObserver.onNext(UnlockSeatsResponse.newBuilder().setSuccess(true).setMessage("Unlocked").build());
        } catch (Exception e) {
            log.warn("Unlock failed", e);
            String msg = e.getMessage() != null ? e.getMessage() : "Unlock failed";
            responseObserver.onNext(UnlockSeatsResponse.newBuilder().setSuccess(false).setMessage(msg).build());
        }
        responseObserver.onCompleted();
    }

    @Override
    public void confirmSeats(ConfirmSeatsRequest request, StreamObserver<ConfirmSeatsResponse> responseObserver) {
        try {
            for (String seatId : request.getSeatIdsList()) {
                String key = "lock:show:" + request.getShowId() + ":seat:" + seatId;
                redLockProvider.forceUnlockByKey(key);
            }
            responseObserver.onNext(ConfirmSeatsResponse.newBuilder().setSuccess(true).setMessage("Confirmed").build());
        } catch (Exception e) {
            log.warn("Confirm failed", e);
            String msg = e.getMessage() != null ? e.getMessage() : "Confirm failed";
            responseObserver.onNext(ConfirmSeatsResponse.newBuilder().setSuccess(false).setMessage(msg).build());
        }
        responseObserver.onCompleted();
    }

    private void unlockAll(List<RLock> locks) {
        for (RLock lock : locks) {
            try {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            } catch (Exception ignored) {
            }
        }
    }
}
