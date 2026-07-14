package com.elara.spring.app.bankapp.entities;

public enum AccountStatus {
    ACTIVE, //activa -> puede operar normalmente
    BLOCKED, //bloqueada temporalmente
    FROZEN, //congelada por seguridad
    CLOSED, //cerrada definitivamente (sin recuperacion)
    SUSPENDED //suspendida por revision
}
