package com.watchjobs.i18n

data class LandingFeature(val title: String, val description: String, val bullets: List<String>)
data class LandingBlip(val title: String, val subtitle: String, val score: String? = null)
data class LandingFaq(val question: String, val answer: String)
data class LandingDownload(val name: String, val description: String, val meta: String, val button: String)

// Copy da landing, igual à do protótipo aprovado (docs/prototipos-landing/prototipo-4-final).
class LandingStrings internal constructor(private val en: Boolean) {
    private fun t(pt: String, en: String) = if (this.en) en else pt

    val navFeatures = t("Funcionalidades", "Features")
    val navFaq = t("Perguntas frequentes", "FAQ")
    val login = t("Entrar", "Log in")
    val signup = t("Criar conta", "Sign up")
    val logoHome = t("WatchJobs, página inicial", "WatchJobs, home")

    // Título do hero: o trecho em destaque fica com fundo vermelho.
    val heroTitleStart = t("Pare de perder vagas ", "Never lose track of a job ")
    val heroTitleHighlight = t("de vista.", "again.")
    val heroSubtitle = t(
        "Salve vagas, registre cada candidatura e acompanhe entrevistas, testes e propostas em um quadro kanban que avança junto com você.",
        "Save jobs, log every application and follow interviews, tests and offers on a kanban board that moves forward with you."
    )
    val heroChecks = listOf(
        t("Kanban com duas visões", "Kanban with two views"),
        t("Avisos de vagas e entrevistas", "Job and interview alerts"),
        t("Web, desktop e Android", "Web, desktop and Android")
    )
    val blips = listOf(
        LandingBlip(t("Desenvolvedor Kotlin", "Kotlin Developer"), "Acme Tech", "94%"),
        LandingBlip(t("Entrevista amanhã, 14:00", "Interview tomorrow, 2 PM"), t("Tech Lead Mobile · Lumen Pay", "Mobile Tech Lead · Lumen Pay")),
        LandingBlip(t("Busca concluída", "Search finished"), t("12 vagas novas para você", "12 new jobs for you")),
        LandingBlip(t("Proposta recebida", "Offer received"), t("Engenheiro Kotlin Sênior · Acme Tech", "Senior Kotlin Engineer · Acme Tech"))
    )

    val featKicker = t("Funcionalidades", "Features")
    val featTitle = t("Cada etapa da sua busca, sob controle", "Every step of your job search, under control")
    val featSubtitle = t(
        "O WatchJobs junta o que hoje fica espalhado entre planilhas, e-mails e abas do navegador.",
        "WatchJobs brings together what is usually scattered across spreadsheets, emails and browser tabs."
    )
    val extras = listOf(
        t("Assistente de perfil", "Profile assistant"),
        t("Importação do LinkedIn", "LinkedIn import"),
        t("Tour guiado", "Guided tour"),
        t("Vagas por match", "Match-ranked jobs"),
        t("Tema claro e escuro", "Light and dark theme")
    )
    val features = listOf(
        LandingFeature(
            t("Um quadro kanban, duas formas de ver", "One kanban board, two ways to see it"),
            t(
                "Arraste os cartões de Salvas até Oferta. Alterne entre a visão simplificada, para o panorama, e a detalhada, que separa cada etapa do processo.",
                "Drag cards from Saved to Offer. Switch between the simplified view, for the big picture, and the detailed view, which splits every stage of the process."
            ),
            listOf(
                t("Visão simplificada e detalhada", "Simplified and detailed views"),
                t("Arrastar e soltar entre colunas", "Drag and drop between columns"),
                t("Histórico de cada candidatura", "Full history for each application")
            )
        ),
        LandingFeature(
            t("Filtros que encontram a vaga certa", "Filters that find the right job"),
            t(
                "Busque por cargo, empresa ou qualquer palavra da descrição. As vagas chegam ordenadas pelo match com o seu perfil.",
                "Search by title, company or any word in the description. Jobs arrive ranked by how well they match your profile."
            ),
            listOf(
                t("Ordenação pelo match do perfil", "Ranked by profile match"),
                t("Local, modo de trabalho, nível e contrato", "Location, work mode, seniority and contract"),
                t("Busca no texto da descrição", "Full-text search in descriptions")
            )
        ),
        LandingFeature(
            t("Avisos que chegam na hora certa", "Notifications that arrive at the right time"),
            t(
                "Vagas novas acima da sua nota mínima, buscas concluídas, entrevistas e lembretes das suas candidaturas, sem precisar abrir o app para conferir.",
                "New jobs above your minimum score, finished searches, interviews and reminders about your applications, without opening the app to check."
            ),
            listOf(
                t("Nota mínima de match ajustável", "Adjustable minimum match score"),
                t("No app, por e-mail ou push no celular", "In the app, by email or mobile push"),
                t("Envio imediato ou resumo diário", "Instant delivery or daily digest")
            )
        ),
        LandingFeature(
            t("Analytics para entender o seu funil", "Analytics to understand your funnel"),
            t(
                "Quantas candidaturas viram entrevista? Quantas chegam à proposta? Os indicadores são calculados a partir das suas movimentações reais.",
                "How many applications turn into interviews? How many reach an offer? Metrics are calculated from your real activity."
            ),
            listOf(
                t("Funil e conversão entre etapas", "Funnel and stage-to-stage conversion"),
                t("Evolução semanal e atividade mensal", "Weekly progress and monthly activity"),
                t("Candidaturas por etapa e por área", "Applications by stage and field")
            )
        ),
        LandingFeature(
            t("Currículos e cartas para cada vaga", "Résumés and cover letters for every job"),
            t(
                "Gere um currículo adaptado ou uma carta de apresentação para a vaga salva, a partir do seu perfil. Edite, compare versões e exporte.",
                "Generate a tailored résumé or cover letter for a saved job from your profile. Edit it, compare versions and export."
            ),
            listOf(
                t("Currículo base a partir do perfil", "Base résumé built from your profile"),
                t("Histórico de versões com restauração", "Version history with restore"),
                t("Exportação em PDF e Word", "Export to PDF and Word")
            )
        )
    )

    // Mini-telas desenhadas nas funcionalidades
    val tabBoard = t("Candidaturas", "Applications")
    val viewSimple = t("Simplificada", "Simplified")
    val viewDetailed = t("Detalhada", "Detailed")
    val colSaved = t("Salvas", "Saved")
    val colReview = t("Em análise", "In review")
    val colInterview = t("Entrevista", "Interview")
    val colTest = t("Teste técnico", "Tech test")
    val colOffer = t("Oferta", "Offer")
    val c1Role = t("Desenvolvedor Kotlin", "Kotlin Developer")
    val c1Meta = t("Acme Tech · Remoto", "Acme Tech · Remote")
    val c3Role = t("Analista de QA", "QA Analyst")
    val c4Role = t("Dev Android Pleno", "Android Developer")
    val c4Meta = t("Nimbus Labs · Remoto", "Nimbus Labs · Remote")
    val c5Role = t("Engenheiro de Software", "Software Engineer")
    val c5Meta = "Vértice · Curitiba"
    val c5Tag = t("RH, seg. 10:00", "HR, Mon 10 AM")
    val c6Role = t("Tech Lead Mobile", "Mobile Tech Lead")
    val c6Tag = t("Entrega sexta", "Due Friday")
    val c8Role = t("Engenheiro Kotlin Sênior", "Senior Kotlin Engineer")
    val c8Meta = t("Acme Tech · Remoto", "Acme Tech · Remote")
    val c8Tag = t("Proposta", "Offer")
    val yesterday = t("ontem", "yesterday")
    val now = t("agora", "now")
    val m1Label = t(
        "Exemplo da visão detalhada do quadro, com as colunas Em análise, Entrevista, Teste técnico e Oferta.",
        "Example of the detailed board view, with In review, Interview, Technical test and Offer columns."
    )
    val m2Label = t(
        "Exemplo do painel de filtros com modo de trabalho, nível e contrato, e a lista de vagas ordenada por match.",
        "Example of the filter panel with work mode, seniority and contract, and the job list ranked by match."
    )
    val m2Mode = t("Modo de trabalho", "Work mode")
    val m2Remote = t("Remoto", "Remote")
    val m2Hybrid = t("Híbrido", "Hybrid")
    val m2Onsite = t("Presencial", "On-site")
    val m2Level = t("Nível", "Seniority")
    val m2Junior = t("Júnior", "Junior")
    val m2Mid = t("Pleno", "Mid-level")
    val m2Senior = t("Sênior", "Senior")
    val m2Contract = t("Contrato", "Contract")
    val m2Clt = t("CLT", "Full-time")
    val m2Pj = t("PJ", "Contractor")
    val m3Label = t(
        "Exemplo do menu de notificações com quatro avisos, dois deles não lidos.",
        "Example of the notification menu with four alerts, two of them unread."
    )
    val m3Title = t("NOTIFICAÇÕES", "NOTIFICATIONS")
    val m3MarkAll = t("MARCAR TODAS COMO LIDAS", "MARK ALL AS READ")
    val m3More = t("Ver mais", "See more")
    val notifications = listOf(
        LandingBlip(t("Nova vaga com 94% de match", "New job with a 94% match"), t("Desenvolvedor Kotlin · Acme Tech", "Kotlin Developer · Acme Tech"), t("agora", "now")),
        LandingBlip(t("Entrevista amanhã, 14:00", "Interview tomorrow, 2 PM"), t("Tech Lead Mobile · Lumen Pay", "Mobile Tech Lead · Lumen Pay"), "1 h"),
        LandingBlip(t("Busca concluída: 12 vagas novas", "Search finished: 12 new jobs"), t("Cargos: Android, Kotlin", "Roles: Android, Kotlin"), "3 h"),
        LandingBlip(t("Lembrete: enviar o teste técnico", "Reminder: submit the technical test"), t("Tech Lead Mobile · prazo sexta", "Mobile Tech Lead · due Friday"), t("ontem", "yesterday"))
    )
    val m4Label = t(
        "Exemplo do analytics: 31 candidaturas, 9 entrevistas e 2 propostas, com o funil de candidaturas.",
        "Analytics example: 31 applications, 9 interviews and 2 offers, with the application funnel."
    )
    val m4Title = t("FUNIL DE CANDIDATURAS", "APPLICATION FUNNEL")
    val m4Period = t("ÚLTIMOS 90 DIAS", "LAST 90 DAYS")
    val m4Applications = t("Candidaturas", "Applications")
    val m4Interviews = t("Entrevistas", "Interviews")
    val m4Offers = t("Propostas", "Offers")
    val m5Label = t(
        "Exemplo de currículo adaptado para uma vaga, com histórico de versões e botões de exportação.",
        "Example of a résumé tailored to a job, with version history and export buttons."
    )
    val m5Doc = t("Currículo · Tech Lead Mobile", "Résumé · Mobile Tech Lead")
    val m5Versions = t("VERSÕES", "VERSIONS")
    val m5Ago = t("há 3 dias", "3 days ago")
    val m5Pdf = t("Exportar PDF", "Export PDF")
    val m5Word = t("Exportar Word", "Export Word")

    val faqKicker = t("Dúvidas", "Questions")
    val faqTitle = t("Perguntas frequentes", "Frequently asked questions")
    val faqSubtitle = t("Ficou alguma dúvida? Escreva para ", "Still have a question? Write to ")
    val faqs = listOf(
        LandingFaq(
            t("Qual a diferença entre vaga salva e candidatura?", "What is the difference between a saved job and an application?"),
            t(
                "A vaga salva é uma oportunidade que chamou sua atenção. A candidatura é o processo seletivo que começa quando você se candidata a ela. Cada vaga tem no máximo uma candidatura, e mudar a etapa da candidatura atualiza o status da vaga.",
                "A saved job is an opportunity that caught your eye. An application is the hiring process that starts when you apply to it. Each job has at most one application, and changing the application stage updates the job status."
            )
        ),
        LandingFaq(
            t("Posso usar no celular e no computador?", "Can I use it on my phone and my computer?"),
            t(
                "Sim. O WatchJobs funciona na web, no desktop e no Android, com a mesma conta e os mesmos dados em todos eles.",
                "Yes. WatchJobs runs on the web, on desktop and on Android, with the same account and the same data everywhere."
            )
        ),
        LandingFaq(
            t("Preciso cadastrar todas as vagas à mão?", "Do I have to add every job by hand?"),
            t(
                "Não. A busca traz vagas reais coletadas de fontes como Greenhouse e Adzuna, ordenadas pelo match com o seu perfil, e você salva com um clique. Também dá para cadastrar qualquer vaga manualmente.",
                "No. Search brings real jobs collected from sources such as Greenhouse and Adzuna, ranked by how well they match your profile, and you save them with one click. You can also add any job manually."
            )
        ),
        LandingFaq(
            t("Como funciona a importação do LinkedIn?", "How does the LinkedIn import work?"),
            t(
                "Envie o PDF do seu perfil do LinkedIn, um currículo (PDF, DOCX ou TXT) ou o ZIP com a cópia dos seus dados. O WatchJobs mostra uma prévia e você escolhe o que aplicar ao perfil.",
                "Upload your LinkedIn profile PDF, a résumé (PDF, DOCX or TXT) or the ZIP with a copy of your data. WatchJobs shows a preview and you choose what to apply to your profile."
            )
        ),
        LandingFaq(
            t("Posso escolher como e quando recebo os avisos?", "Can I choose how and when I get notified?"),
            t(
                "Sim. Nas preferências você define a nota mínima de match, liga ou desliga os avisos no app, por e-mail e por push no celular, e escolhe entre envio imediato ou resumo diário.",
                "Yes. In your preferences you set the minimum match score, turn in-app, email and mobile push notifications on or off, and choose between instant delivery or a daily digest."
            )
        )
    )

    val dlNav = t("Baixar o app", "Download the app")
    val dlKicker = t("Baixar o app", "Download the app")
    val dlTitle = t("Baixe o WatchJobs", "Get WatchJobs")
    val dlSubtitle = t(
        "Use no celular, no computador ou direto no navegador. A conta e os dados são os mesmos em todos.",
        "Use it on your phone, on your computer or right in the browser. Same account and same data everywhere."
    )
    val dlAndroid = LandingDownload(
        "Android",
        t("Instale o aplicativo no celular e receba os avisos das suas candidaturas.", "Install the app on your phone and get alerts about your applications."),
        t("Arquivo APK", "APK file"),
        t("Baixar APK", "Download APK")
    )
    val dlWindows = LandingDownload(
        "Windows",
        t("Aplicativo para desktop, com o quadro sempre à mão no computador.", "Desktop app that keeps your board one click away on your computer."),
        t("Instalador para Windows", "Windows installer"),
        t("Baixar para Windows", "Download for Windows")
    )
    val dlWeb = LandingDownload(
        "Web",
        t("Sem instalar nada: entre com a sua conta e use pelo navegador.", "Nothing to install: log in with your account and use it in the browser."),
        t("Qualquer navegador moderno", "Any modern browser"),
        t("Usar na web", "Use on the web")
    )
    val dlAll = t("Todas as versões ficam na ", "All versions are on the ")
    val dlAllLink = t("página de releases do GitHub", "GitHub releases page")

    val ctaTitle = t("Sua próxima proposta começa com uma vaga salva.", "Your next offer starts with a saved job.")
    val ctaSubtitle = t(
        "Crie sua conta e tenha vagas, candidaturas, entrevistas e documentos no mesmo lugar.",
        "Create your account and keep jobs, applications, interviews and documents in one place."
    )
    val ctaButton = t("Criar minha conta", "Create my account")

    val footTagline = t("Acompanhe vagas, candidaturas e entrevistas em um só lugar.", "Track jobs, applications and interviews in one place.")
    val footLegal = t("Legal", "Legal")
    val footPrivacy = t("Política de Privacidade", "Privacy Policy")
    val footTerms = t("Termos de Uso", "Terms of Use")
    val footConnect = t("Conecte-se", "Connect")
    val footGithub = t("GitHub do projeto", "Project on GitHub")
    val footContact = t("Contato", "Contact")
    val footCopy = t("© 2026 WatchJobs. Todos os direitos reservados.", "© 2026 WatchJobs. All rights reserved.")
}
