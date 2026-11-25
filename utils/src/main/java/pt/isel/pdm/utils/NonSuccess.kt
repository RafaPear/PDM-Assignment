package pt.isel.pdm.utils

class NonSuccess<out N>(val value: N) : Either<N, Nothing>()