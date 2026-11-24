package com.example.communitracker.core;

/**
 * Quem está executando o caso de uso, em termos neutros (sem Spring Security/HTTP).
 * O adaptador de entrada traduz o token JWT para este record.
 */
public record Requester(String subject, boolean privileged) {

    /** Gerentes/administradores acessam qualquer conta; os demais, apenas as próprias. */
    public boolean canAccessAccountOf(String owner) {
        return privileged || (subject != null && subject.equals(owner));
    }
}
