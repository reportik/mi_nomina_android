package com.iteknia.minomina.api

object Errors {
    const val STATUS_CODE_UNPROCESSABLE = 422;

    const val FORBIDDEN = 0x10;
    const val INVALID_API_KEY = 0x11;
    const val INVALID_DEVICE_TOKEN = 0x12;
    const val LOGIN_FAIL = 0x13;

    const val INVALID_PARAMS = 0x20;
    const val INVALID_INPUT = 0x21;

    const val ENTITY_ALREADY_EXISTS = 0x30;
    const val ENTITY_DOES_NOT_EXISTS = 0x31;
    const val APP_NEEDS_UPDATE = 0x32;

    const val CUSTOM_ERROR = 0xff;
    const val ERROR_ENTITY_EXISTS = "ENTITYEXISTS";
    const val ERROR_ENTITY_NOT_EXISTS = "ENTITYNOTEXISTS";
}