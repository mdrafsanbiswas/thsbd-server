package com.app.utils

fun okArray(json: String) =
    """{"success":true,"data":$json,"error":null}"""

fun okObject(json: String) =
    """{"success":true,"data":$json,"error":null}"""

fun error(message: String) =
    """{"success":false,"data":null,"error":"$message"}"""
