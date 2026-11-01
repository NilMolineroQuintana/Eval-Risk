package nil.eval.risk

sealed class AppError(open val message: String) {
    object Ok : Auth("Ok")
    object MissingFields : AppError("Faltan campos obligatorios.")
    object Network: AppError("No hay conexión a internet.")
    object Unknown : AppError("Ha ocurrido un error desconocido.")
    sealed class Auth(override val message: String) : AppError(message) {
        object UserAlreadyExists : Auth("Este usuario ya se encuentra registrado.")
        object WeakPassword : Auth("La contraseña debe tener al menos 8 caracteres.")
        object InvalidCredentials : Auth("El correo o la contraseña son incorrectos.")
        object WrongFormatEmail : Auth("El formato del correo electrónico es incorrecto.")
    }

    sealed class Location(override val message: String) : AppError(message) {
        object NotFound : Location("No se ha encontrado la ubicación.")
    }
}