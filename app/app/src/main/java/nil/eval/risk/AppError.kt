package nil.eval.risk

sealed class AppError(open val message: String) {
    object Ok : Auth("Ok")
    object MissingFields : AppError("Faltan campos obligatorios.")
    object Network: AppError("No hay conexión a internet.")
    object Unknown : AppError("Ha ocurrido un error desconocido.")
    object NotLoggedIn : AppError("No hay ninguna sesión iniciada.")
    sealed class Auth(override val message: String) : AppError(message) {
        object UserAlreadyExists : Auth("Este usuario ya se encuentra registrado.")
        object WeakPassword : Auth("La contraseña debe tener al menos 8 caracteres.")
        object InvalidCredentials : Auth("El correo o la contraseña son incorrectos.")
        object WrongFormatEmail : Auth("El formato del correo electrónico es incorrecto.")
    }

    sealed class User(override val message: String) : AppError(message) {
        object InvalidPin : User("El PIN debe tener entre 4 y 6 dígitos.")
        object WrongPin : User("El PIN es incorrecto.")
        object LoadFailed : User("No se ha podido cargar la configuración del usuario.")
    }

    sealed class Link(override val message: String) : AppError(message) {
        object InvalidCode : Link("El código no es válido o ha caducado.")
        object SelfLink : Link("No puedes vincularte contigo mismo.")
        object CodeGenerationFailed : Link("No se ha podido generar el código de vinculación.")
    }

    sealed class Location(override val message: String) : AppError(message) {
        object NotFound : Location("No se ha encontrado la ubicación.")
    }

    sealed class Telemetry(override val message: String) : AppError(message) {
        object PermissionDenied : Telemetry("Faltan permisos de ubicación, actividad física o notificaciones.")
    }
}