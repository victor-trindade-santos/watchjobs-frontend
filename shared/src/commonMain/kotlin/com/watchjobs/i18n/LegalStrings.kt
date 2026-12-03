package com.watchjobs.i18n

data class LegalSection(val title: String, val paragraphs: List<String>)

// Texto-base da Política de Privacidade (LGPD) e dos Termos de Uso. Precisa de revisão jurídica antes de valer.
class LegalStrings internal constructor(private val en: Boolean) {
    private fun t(pt: String, en: String) = if (this.en) en else pt

    val back = t("Voltar", "Back")
    val updated = t("Última atualização: dezembro de 2026", "Last updated: December 2026")
    val reviewNotice = t(
        "Texto-base em revisão jurídica: pode mudar antes da versão definitiva.",
        "Draft text pending legal review: it may change before the final version."
    )
    val contactLabel = t("Contato: ", "Contact: ")

    val privacyTitle = t("Política de Privacidade", "Privacy Policy")
    val privacyIntro = t(
        "Esta política explica quais dados pessoais o WatchJobs trata, por que, por quanto tempo e como você exerce os seus direitos, de acordo com a Lei Geral de Proteção de Dados (Lei nº 13.709/2018, LGPD).",
        "This policy explains which personal data WatchJobs processes, why, for how long and how you can exercise your rights, in line with the Brazilian General Data Protection Law (Law No. 13,709/2018, LGPD)."
    )
    val privacySections = listOf(
        LegalSection(
            t("1. Dados que coletamos", "1. Data we collect"),
            listOf(
                t(
                    "Dados de cadastro: nome, sobrenome, data de nascimento, e-mail e senha (guardada apenas de forma criptografada).",
                    "Account data: first name, last name, date of birth, email and password (stored only in encrypted form)."
                ),
                t(
                    "Dados de perfil: cargo, experiências, formação, habilidades, preferências de vaga e de notificação que você informar ou importar.",
                    "Profile data: role, experience, education, skills, job and notification preferences that you enter or import."
                ),
                t(
                    "Vagas e candidaturas: vagas salvas, etapas, entrevistas, anotações e o histórico de movimentações.",
                    "Jobs and applications: saved jobs, stages, interviews, notes and the history of changes."
                ),
                t(
                    "Documentos: currículos, cartas de apresentação e arquivos que você enviar (por exemplo, o PDF do LinkedIn).",
                    "Documents: résumés, cover letters and files you upload (for example, your LinkedIn PDF)."
                ),
                t(
                    "Login com Google (opcional): se você entrar ou criar a conta com o Google, recebemos do Google o seu nome, e-mail (verificado) e um identificador da conta Google. Não recebemos a sua senha do Google e não acessamos outros dados da sua conta Google. Contas criadas assim não têm senha no WatchJobs até você definir uma.",
                    "Sign in with Google (optional): if you sign in or create your account with Google, we receive from Google your name, (verified) email and a Google account identifier. We do not receive your Google password and do not access other data from your Google account. Accounts created this way have no WatchJobs password until you set one."
                ),
                t(
                    "Dados sensíveis opcionais: grupos afirmativos autodeclarados (PcD, pessoa negra, indígena, mulher, pessoa trans, LGBTQIA+, 50+), tratados somente com o seu consentimento específico (LGPD art. 11, I), apenas para filtrar vagas afirmativas. Você pode apagá-los e retirar o consentimento a qualquer momento em Perfil > Grupos afirmativos. Para comprovar o consentimento, guardamos apenas um registro mínimo de cada concessão e retirada (data e hora, versão do texto e a ação), sem os grupos informados; você pode consultá-lo na mesma tela.",
                    "Optional sensitive data: self-declared affirmative groups (people with disabilities, Black people, Indigenous people, women, trans people, LGBTQIA+, 50+), processed only with your specific consent (LGPD art. 11, I), solely to filter affirmative jobs. You can delete them and withdraw consent at any time in Profile > Affirmative groups. To prove consent, we keep only a minimal record of each grant and withdrawal (date and time, text version and the action), without the groups you reported; you can view it on the same screen."
                ),
                t(
                    "Dados técnicos mínimos: registros de acesso e o token de sessão guardado no seu dispositivo.",
                    "Minimal technical data: access logs and the session token stored on your device."
                )
            )
        ),
        LegalSection(
            t("2. Para que usamos", "2. How we use it"),
            listOf(
                t(
                    "Criar e manter a sua conta, autenticar o acesso e recuperar a senha.",
                    "Create and maintain your account, authenticate access and reset your password."
                ),
                t(
                    "Organizar vagas e candidaturas, calcular o match com o seu perfil e gerar indicadores e documentos.",
                    "Organize jobs and applications, calculate how well they match your profile and generate metrics and documents."
                ),
                t(
                    "Países-alvo, escopo das vagas remotas e idiomas do seu perfil são dados não sensíveis, usados para filtrar e ordenar as vagas que aparecem na busca, no feed e nos avisos.",
                    "Target countries, the scope of remote jobs and the languages in your profile are non-sensitive data, used to filter and rank the jobs shown in search, the feed and notifications."
                ),
                t(
                    "Enviar os avisos que você escolher (no app, por e-mail ou push).",
                    "Send the notifications you choose (in the app, by email or push)."
                ),
                t(
                    "Manter a segurança do serviço e cumprir obrigações legais.",
                    "Keep the service secure and comply with legal obligations."
                )
            )
        ),
        LegalSection(
            t("3. Bases legais", "3. Legal bases"),
            listOf(
                t(
                    "Tratamos os dados para executar o serviço que você contratou ao criar a conta, para cumprir obrigações legais, com base no legítimo interesse (segurança e melhoria do serviço) e, quando necessário, com o seu consentimento, que pode ser revogado a qualquer momento.",
                    "We process data to provide the service you signed up for, to comply with legal obligations, based on legitimate interest (security and service improvement) and, when required, with your consent, which you can withdraw at any time."
                ),
                t(
                    "Dados sensíveis (grupos afirmativos): consentimento específico e destacado (LGPD art. 11, I). Registro mínimo do consentimento: cumprimento do dever de comprovar o consentimento (LGPD art. 8º, §2º).",
                    "Sensitive data (affirmative groups): specific and prominent consent (LGPD art. 11, I). Minimal consent record: compliance with the duty to prove consent (LGPD art. 8, §2)."
                )
            )
        ),
        LegalSection(
            t("4. Compartilhamento", "4. Sharing"),
            listOf(
                t(
                    "Não vendemos os seus dados. Eles só são compartilhados com fornecedores necessários para o funcionamento do serviço (hospedagem, envio de e-mails e notificações) ou quando exigido por lei ou autoridade competente.",
                    "We do not sell your data. It is only shared with providers needed to run the service (hosting, email and notification delivery) or when required by law or a competent authority."
                ),
                t(
                    "Google: ao usar o login com Google, o Google trata os seus dados conforme a política de privacidade dele. Enviamos ao Google apenas o necessário para validar o login; não compartilhamos os seus dados do WatchJobs com o Google.",
                    "Google: when you use Sign in with Google, Google processes your data under its own privacy policy. We send Google only what is needed to validate the sign-in; we do not share your WatchJobs data with Google."
                )
            )
        ),
        LegalSection(
            t("5. Por quanto tempo guardamos", "5. How long we keep it"),
            listOf(
                t(
                    "Enquanto a conta estiver ativa. Ao excluir a conta, os dados pessoais são apagados, exceto o que a lei exigir que seja mantido por mais tempo.",
                    "For as long as your account is active. When you delete your account, personal data is erased, except what the law requires us to keep for longer."
                ),
                t(
                    "Grupos afirmativos: até você apagá-los ou excluir a conta. Registro mínimo do consentimento: até a exclusão da conta.",
                    "Affirmative groups: until you delete them or delete your account. Minimal consent record: until your account is deleted."
                )
            )
        ),
        LegalSection(
            t("6. Seus direitos", "6. Your rights"),
            listOf(
                t(
                    "Como titular, você pode confirmar se tratamos os seus dados, acessá-los, corrigi-los, pedir anonimização, bloqueio ou eliminação, solicitar a portabilidade, saber com quem foram compartilhados e revogar o consentimento.",
                    "As the data subject, you can confirm whether we process your data, access it, correct it, request anonymization, blocking or deletion, request portability, learn who it was shared with and withdraw consent."
                ),
                t(
                    "Boa parte disso pode ser feita no próprio app (perfil, documentos e exclusão de conta). Para o restante, escreva para o contato abaixo.",
                    "Much of this can be done in the app itself (profile, documents and account deletion). For anything else, write to the contact below."
                )
            )
        ),
        LegalSection(
            t("7. Segurança", "7. Security"),
            listOf(
                t(
                    "Usamos conexão criptografada, senhas protegidas por hash e acesso restrito aos dados. Nenhum sistema é totalmente imune a incidentes; se algum afetar você, avisaremos conforme a LGPD.",
                    "We use encrypted connections, hashed passwords and restricted access to data. No system is fully immune to incidents; if one affects you, we will notify you as required by the LGPD."
                )
            )
        ),
        LegalSection(
            t("8. Contato", "8. Contact"),
            listOf(
                t(
                    "Dúvidas ou pedidos sobre os seus dados podem ser enviados para o e-mail abaixo.",
                    "Questions or requests about your data can be sent to the email below."
                )
            )
        )
    )

    val termsTitle = t("Termos de Uso", "Terms of Use")
    val termsIntro = t(
        "Ao criar uma conta ou usar o WatchJobs, você concorda com estes termos. Leia com atenção.",
        "By creating an account or using WatchJobs, you agree to these terms. Please read them carefully."
    )
    val termsSections = listOf(
        LegalSection(
            t("1. O serviço", "1. The service"),
            listOf(
                t(
                    "O WatchJobs ajuda a organizar a busca por emprego: salvar vagas, acompanhar candidaturas, receber avisos e gerar documentos. Vagas de terceiros são exibidas como encontradas nas fontes, sem garantia de disponibilidade ou de contratação.",
                    "WatchJobs helps you organize your job search: save jobs, track applications, get notifications and generate documents. Third-party jobs are shown as found at their sources, with no guarantee of availability or hiring."
                )
            )
        ),
        LegalSection(
            t("2. Sua conta", "2. Your account"),
            listOf(
                t(
                    "Você é responsável pelas informações que cadastra e por manter a sua senha em sigilo. Avise-nos se suspeitar de acesso indevido.",
                    "You are responsible for the information you enter and for keeping your password secret. Let us know if you suspect unauthorized access."
                ),
                t(
                    "Você pode excluir a conta a qualquer momento nas configurações.",
                    "You can delete your account at any time in the settings."
                )
            )
        ),
        LegalSection(
            t("3. Seu conteúdo", "3. Your content"),
            listOf(
                t(
                    "Os dados, anotações e documentos que você envia continuam sendo seus. Você nos autoriza a tratá-los apenas para oferecer o serviço, conforme a Política de Privacidade.",
                    "The data, notes and documents you upload remain yours. You authorize us to process them only to provide the service, as described in the Privacy Policy."
                ),
                t(
                    "Documentos gerados automaticamente são sugestões: revise antes de enviar a um recrutador.",
                    "Automatically generated documents are suggestions: review them before sending them to a recruiter."
                )
            )
        ),
        LegalSection(
            t("4. Uso adequado", "4. Acceptable use"),
            listOf(
                t(
                    "Não use o serviço para fins ilegais, para enviar conteúdo de terceiros sem autorização nem para tentar acessar dados de outras pessoas ou sobrecarregar o sistema.",
                    "Do not use the service for illegal purposes, to upload third-party content without permission, or to try to access other people's data or overload the system."
                )
            )
        ),
        LegalSection(
            t("5. Responsabilidades", "5. Liability"),
            listOf(
                t(
                    "O serviço é oferecido como está. Trabalhamos para mantê-lo disponível e correto, mas não respondemos por decisões de contratação, por informações das fontes de vagas ou por indisponibilidades temporárias.",
                    "The service is provided as is. We work to keep it available and accurate, but we are not responsible for hiring decisions, information from job sources or temporary outages."
                )
            )
        ),
        LegalSection(
            t("6. Alterações", "6. Changes"),
            listOf(
                t(
                    "Estes termos podem mudar. Mudanças relevantes serão avisadas no app ou por e-mail; continuar usando o serviço depois disso significa concordar com a nova versão.",
                    "These terms may change. Relevant changes will be announced in the app or by email; continuing to use the service afterwards means you accept the new version."
                )
            )
        ),
        LegalSection(
            t("7. Contato e foro", "7. Contact and jurisdiction"),
            listOf(
                t(
                    "Estes termos seguem a legislação brasileira. Dúvidas podem ser enviadas para o e-mail abaixo.",
                    "These terms are governed by Brazilian law. Questions can be sent to the email below."
                )
            )
        )
    )
}
