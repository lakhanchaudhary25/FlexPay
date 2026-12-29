package com.FlexPay.FlexPay.services;
import com.FlexPay.FlexPay.dto.request.TransferRequest;
import com.FlexPay.FlexPay.dto.response.TransactionDetailResponse;
import com.FlexPay.FlexPay.dto.response.TransactionHistoryResponse;
import com.FlexPay.FlexPay.dto.response.TransferResponse;
import com.FlexPay.FlexPay.entities.Transaction;
import com.FlexPay.FlexPay.entities.Wallet;
import com.FlexPay.FlexPay.enums.WalletStatus;
import com.FlexPay.FlexPay.exception.*;
import com.FlexPay.FlexPay.mapper.TransactionMapper;
import com.FlexPay.FlexPay.repository.TransactionRepository;
import com.FlexPay.FlexPay.repository.WalletRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import static com.FlexPay.FlexPay.enums.Status.SUCCESS;
import static com.FlexPay.FlexPay.enums.TransactionType.TRANSFER;


@Service
public class TransferServiceImpl implements TransferService{


    private final TransactionMapper mapper;
    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    public TransferServiceImpl(TransactionMapper mapper,TransactionRepository transactionRepository1, WalletRepository walletRepository1){
        this.mapper=mapper;
        this.transactionRepository = transactionRepository1;
        this.walletRepository = walletRepository1;
    }
    @Transactional
    @Override
    public TransferResponse transfer(TransferRequest request, Long userId, String idempotencyKey) {

        //cheap check
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalAmountException("Invalid amount entered.");
        }
        //cheap check
        if(userId
                .equals(request.getReceiverId())){

            throw new SelfTransferException("Self Transfer is not allowed");
        }
        //database query
        // Determine a consistent lock order using USER IDs
        Long firstUserId = Math.min(userId, request.getReceiverId());
        Long secondUserId = Math.max(userId, request.getReceiverId());

// Acquire locks in ascending user ID order
        Wallet firstWallet = walletRepository.findByUserIdForUpdate(firstUserId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet Not Found"));

        Wallet secondWallet = walletRepository.findByUserIdForUpdate(secondUserId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet Not Found"));

// Restore the actual sender-receiver relationship
        Wallet sender;
        Wallet receiver;

        if (userId.equals(firstUserId)) {
            sender = firstWallet;
            receiver = secondWallet;
        } else {
            sender = secondWallet;
            receiver = firstWallet;
        }
        if (sender.getWalletStatus() != WalletStatus.ACTIVE) {
            throw new WalletNotActiveException("Sender wallet is not active");
        }

        if (receiver.getWalletStatus() != WalletStatus.ACTIVE) {
            throw new WalletNotActiveException("Receiver wallet is not active");
        }
        if(sender.getBalance()
                .compareTo(request.getAmount()) < 0){
            throw new InsufficientBalanceException("Not Enough Funds");
        }
        sender.setBalance(sender.getBalance().subtract(request.getAmount()));
        receiver.setBalance(receiver.getBalance().add(request.getAmount()));

        Transaction transaction = mapper.toEntity(request,sender,receiver);
        transaction.setStatus(SUCCESS);
        transaction.setType(TRANSFER);
        transactionRepository.save(transaction);

        return mapper.toTransferResponse("Transfer successfull",transaction);

    }

    @Override
    public TransactionDetailResponse getTransactionDetail(Long id) {
        Wallet wallet = walletRepository.findByUserId(id).orElseThrow(()-> new WalletNotFoundException("wallet not found"));
      Transaction tx=  transactionRepository.findById(wallet.getId())
                .orElseThrow(()->new TransactionNotFoundException("No transaction available"));

        return mapper.toTransactionDetail(tx);
    }

    @Override
    public List<TransactionHistoryResponse> getTransactionHistoryResponse(Long id) {
      Wallet wallet=  walletRepository.findByUserId(id)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found."));
        List<Transaction>transaction= transactionRepository.findTransactionsByWalletIds(wallet.getId());
        return transaction.stream().map(mapper::transactionHistoryResponse).toList();
    }
}
