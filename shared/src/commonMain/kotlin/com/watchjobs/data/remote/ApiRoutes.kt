package com.watchjobs.data.remote

// Rotas de autenticação num lugar só. O backend atende /login e /register; se ele passar a usar
// /signin e /signup, basta trocar estas duas constantes (o ApiClient e o modo demonstração as usam).
object ApiRoutes {
    const val LOGIN = "/login"
    const val REGISTER = "/register"
    const val REFRESH = "/auth/refresh"
    const val GOOGLE = "/auth/google"
    const val PASSWORD_PREFIX = "/password/"
}
