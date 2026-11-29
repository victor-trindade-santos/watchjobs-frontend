package com.watchjobs.i18n

// Textos traduzidos (PT/EN) da landing, das telas de entrada, das páginas legais, da abertura e dos avisos de sessão.
// O restante do app continua só em português.
class Strings internal constructor(internal val en: Boolean) {
    private fun t(pt: String, en: String) = if (this.en) en else pt

    val languageLabel = t("Idioma", "Language")
    val themeToDark = t("Ativar tema escuro", "Switch to dark theme")
    val themeToLight = t("Ativar tema claro", "Switch to light theme")
    val backToHome = t("Voltar à página inicial", "Back to home")
    val showPassword = t("Mostrar senha", "Show password")
    val hidePassword = t("Ocultar senha", "Hide password")

    // Login
    val loginKicker = t("Entrar", "Log in")
    val loginTitle = t("Bem-vindo de volta.", "Welcome back.")
    val loginSubtitle = t(
        "Acesse sua conta para acompanhar suas vagas e candidaturas.",
        "Log in to keep track of your jobs and applications."
    )
    val emailLabel = t("E-mail", "Email")
    val emailPlaceholder = t("Digite o seu e-mail", "Enter your email")
    val passwordLabel = t("Senha", "Password")
    val passwordPlaceholder = t("Digite a sua senha", "Enter your password")
    val loginButton = t("Entrar", "Log in")
    val forgotPassword = t("Esqueci minha senha", "I forgot my password")
    val noAccount = t("AINDA NÃO TEM CONTA?", "DON'T HAVE AN ACCOUNT?")
    val createAccount = t("Criar conta", "Sign up")

    // Login com Google
    val continueWithGoogle = t("Continuar com Google", "Continue with Google")
    val orDivider = t("ou", "or")
    val googleUnavailable = t(
        "Não foi possível entrar com o Google agora. Tente novamente em instantes.",
        "We couldn't sign you in with Google right now. Please try again shortly."
    )
    val googleNotConfigured = t(
        "O login com Google não está configurado nesta versão do app.",
        "Google sign-in is not configured in this version of the app."
    )
    val googleEmailNotVerified = t(
        "O e-mail da sua conta Google não está verificado. Verifique-o no Google e tente de novo.",
        "Your Google account email is not verified. Verify it with Google and try again."
    )
    val invalidGoogleToken = t(
        "Não foi possível validar o login com o Google. Tente novamente.",
        "We couldn't validate your Google sign-in. Please try again."
    )
    val accountUsesGoogle = t(
        "Esta conta usa o login com Google. Entre com o Google ou use \"Esqueci minha senha\" para criar uma senha.",
        "This account uses Google sign-in. Sign in with Google or use \"Forgot password\" to create a password."
    )
    val forgotPasswordGoogleHint = t(
        "Conta criada com o Google? Defina uma senha aqui.",
        "Created your account with Google? Set a password here."
    )
    val googleDesktopDone = t(
        "Login concluído. Você já pode fechar esta janela e voltar ao WatchJobs.",
        "Sign-in complete. You can close this window and go back to WatchJobs."
    )
    val googleDesktopCancelled = t(
        "Login cancelado. Você já pode fechar esta janela.",
        "Sign-in cancelled. You can close this window."
    )
    val googleDesktopInvalid = t("Pedido inválido.", "Invalid request.")

    // Exclusão de conta sem senha (criada com o Google): confirma digitando o e-mail
    val deleteAccountEmailLabel = t("E-mail da conta", "Account email")
    fun deleteAccountEmailPrompt(email: String) = t(
        "Digite seu e-mail ($email) para confirmar.",
        "Type your email ($email) to confirm."
    )
    val deleteAccountEmailRequired = t("Digite o e-mail da conta.", "Type the account email.")

    // Cadastro
    val signupKicker = t("Criar conta", "Sign up")
    val signupTitle = t("Comece a acompanhar suas vagas.", "Start tracking your job search.")
    val signupSubtitle = t("Leva menos de um minuto.", "It takes less than a minute.")
    val firstName = t("Nome", "First name")
    val lastName = t("Sobrenome", "Last name")
    val birthDate = t("Data de nascimento", "Date of birth")
    val birthDatePlaceholder = t("dd/mm/aaaa", "dd/mm/yyyy")
    val confirmPassword = t("Confirmar senha", "Confirm password")
    val passwordRule = t(
        "Mínimo de 8 caracteres, com pelo menos uma letra e um número.",
        "At least 8 characters, with at least one letter and one number."
    )
    val signupButton = t("Cadastrar", "Create account")
    val clearFields = t("Limpar Campos", "Clear fields")
    val haveAccount = t("Já tenho conta · Entrar", "I already have an account · Log in")

    // Esqueci senha
    val forgotKicker = t("Recuperar senha", "Reset password")
    val forgotTitleEmail = t("Informe o e-mail da conta.", "Enter your account email.")
    val forgotTitleCode = t("Digite o código e a nova senha.", "Enter the code and your new password.")
    val forgotInfo = t(
        "Se o e-mail existir, enviamos um código de 6 dígitos. Ele vale por 15 minutos.",
        "If the email exists, we will send a 6-digit code. It is valid for 15 minutes."
    )
    val sendCode = t("Enviar código", "Send code")
    val code = t("Código", "Code")
    val newPassword = t("Nova senha", "New password")
    val resetPassword = t("Redefinir senha", "Reset password")
    val backToLogin = t("Voltar ao login", "Back to login")

    // Painel da marca nas telas de entrada
    val brandKicker = t("Acompanhe sua busca", "Track your search")
    val brandTitle = t("Cada vaga,\ndo interesse\nà proposta.", "Every job,\nfrom interest\nto offer.")
    val brandTitleShort = t("Cada vaga, do interesse à proposta.", "Every job, from interest to offer.")
    val brandText = t(
        "Salve as vagas que importam, registre cada candidatura e saiba sempre qual é a próxima entrevista.",
        "Save the jobs that matter, log every application and always know when your next interview is."
    )
    val previewInProgress = t("Em processo", "In progress")
    val previewOffers = t("Propostas", "Offers")
    val previewHrInterview = t("Entrevista RH", "HR interview")
    val previewOffer = t("Proposta", "Offer")
    val previewWhen1 = t("Qui 09:30", "Thu 9:30 AM")
    val previewWhen2 = t("Seg 14:00", "Mon 2:00 PM")

    // Avisos (snackbar)
    val signedOut = t("Você saiu da conta.", "You have signed out.")
    val sessionExpired = t("Sua sessão expirou. Entre novamente.", "Your session has expired. Please log in again.")
    val accountDeleted = t("Conta excluída.", "Account deleted.")
    val passwordWasReset = t("Senha redefinida. Entre com a nova senha.", "Password reset. Log in with your new password.")
    val accountCreatedWelcome = t("Conta criada. Bem-vindo ao WatchJobs!", "Account created. Welcome to WatchJobs!")
    val accountCreatedLogin = t("Conta criada. Entre com a sua senha.", "Account created. Log in with your password.")

    // Abertura (splash)
    val splashLoading = t("Carregando o WatchJobs", "Loading WatchJobs")
    val splashSession = t("Verificando a sessão...", "Checking your session...")
    val splashProfile = t("Carregando o perfil...", "Loading your profile...")
    val splashData = t("Vasculhando novas vagas...", "Scanning for new jobs...")
    val splashReady = t("Tudo pronto!", "All set!")
    val splashTipLabel = t("DICA", "TIP")
    val splashTips = listOf(
        t(
            "Arraste os cartões no quadro para mudar a etapa da candidatura.",
            "Drag cards on the board to move an application to the next stage."
        ),
        t(
            "Ajuste a nota mínima de match nas preferências para receber só as vagas que importam.",
            "Set a minimum match score in your preferences to get only the jobs that matter."
        ),
        t(
            "Importe o PDF do seu LinkedIn para preencher o perfil em segundos.",
            "Import your LinkedIn PDF to fill in your profile in seconds."
        ),
        t(
            "Use a visão detalhada do quadro para separar cada etapa do processo.",
            "Use the detailed board view to split every stage of the process."
        ),
        t(
            "Gere um currículo adaptado direto da vaga salva.",
            "Generate a tailored résumé right from a saved job."
        )
    )

    val landing = LandingStrings(en)
    val legal = LegalStrings(en)
}

val PtStrings = Strings(en = false)
val EnStrings = Strings(en = true)
