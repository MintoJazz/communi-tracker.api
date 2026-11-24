package com.example.communitracker.usecase;

import com.example.communitracker.core.Requester;
import com.example.communitracker.core.Result;
import com.example.communitracker.domain.Account;
import com.example.communitracker.interfaces.AccountQueries;

import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class GetAccountUseCase {
    private final AccountQueries accountQueries;

    public GetAccountUseCase(AccountQueries accountQueries) {
        this.accountQueries = accountQueries;
    }

    public Result<Account> execute(Long id) {
        Optional<Account> account = accountQueries.getAccount(id);
        if (account.isEmpty()) return new Result.Failure<>("Conta não encontrada.");
        return new Result.Success<>(account.get());
    }

    /** Variante com controle de propriedade (Cenário 3 da Entrega 1: extratos de terceiros). */
    public Result<Account> execute(Long id, Requester requester) {
        var result = execute(id);
        if (result instanceof Result.Success<Account> success
                && !requester.canAccessAccountOf(success.data().owner())) {
            return new Result.Failure<>("Acesso negado à conta solicitada.", Result.Kind.FORBIDDEN);
        }
        return result;
    }
}
