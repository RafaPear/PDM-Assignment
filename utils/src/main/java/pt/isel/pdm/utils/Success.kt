package pt.isel.pdm.utils

class Success<out S>(val value: S) : Either<Nothing, S>()