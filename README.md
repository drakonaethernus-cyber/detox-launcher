# Detox Launcher

Launcher Android enxuto com digital detox dentro das configurações.

- Tela inicial limpa: relógio, busca, grade de apps e dock. Durante o detox, só aparecem os apps permitidos.
- Configurações por categorias: Detox (iniciar, perfis, modo rigoroso), Launcher (aparência, comportamento, gestos) e Ajuda.
- Perfis com apps permitidos + dias/horários dentro do perfil.
- Modo rigoroso geral: ritual de saída (segurar, digitar a frase, resfriamento), travas de edição e configurações avançadas (acessibilidade, sobrepor, uso, administrador, bateria, bloquear Configurações, boot).
- Serviço de acessibilidade tampa apps fora da whitelist durante o detox ativo.

## Build
GitHub Actions (`.github/workflows/detox-build.yml`) gera o APK debug e publica na release `detox-latest`.
