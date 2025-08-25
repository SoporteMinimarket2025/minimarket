package com.minimarket.app.modelo;

public enum TipoMovimiento {
        CREDITO,
        DEVOLUCION,
        COMPRA,
        ABONO;

        public static TipoMovimiento fromString(String value) {
                return value != null ? TipoMovimiento.valueOf(value.toUpperCase()) : null;
        }

        @Override
        public String toString() {
                return name();
        }
}

