# Relíquia Launcher

Launcher para Android com tema de ruínas antigas e tecnologia rúnica. Feito para o Redmi 12C (Android 13); exige Android 11 ou superior. Sem root, sem anúncios, sem bibliotecas externas e sem internet.

> **Estado:** o APK é compilado pelo GitHub Actions e publicado em **Releases**, mas ainda não foi testado em aparelho. Foram testados no computador apenas o desenho das paisagens, molduras, símbolos e widgets, a lógica de calendário/atalhos (4 testes) e a consistência dos arquivos XML.

## Gerar o APK

### Opção A: na nuvem, sem instalar nada (conta gratuita do GitHub)
1. Crie um repositório e envie o **conteúdo** desta pasta (inclusive a pasta oculta `.github`).
2. Abra a aba **Actions** > **Gerar APK**. A execução começa sozinha no envio.
3. Ao terminar, baixe **ReliquiaLauncher-apk** no fim da página e descompacte: dentro está `app-debug.apk`.

Se falhar, copie a mensagem de erro do passo vermelho para corrigirmos.

### Opção B: Android Studio
1. **Open** > selecione esta pasta e espere a sincronização (precisa de internet na primeira vez).
2. **Build > Build APK(s)**. O arquivo sai em `app/build/outputs/apk/debug/`.

## Instalar no Redmi 12C
1. Passe o APK para o celular, toque nele e permita "instalar apps desconhecidos".
2. Abra o **Relíquia Launcher**, toque e segure um espaço vazio e escolha **Definir como launcher padrão**.
   Caminho manual na MIUI (pode variar): Configurações > Apps > Gerenciar apps > ⋮ > Apps padrão > Início.

A MIUI costuma desativar os gestos de tela cheia com launchers de terceiros e voltar aos três botões. É uma limitação do sistema.

## Como usar
| Ação | Resultado |
|---|---|
| Deslizar para cima | Todos os aplicativos, com busca |
| Deslizar para baixo ou tocar no cristal | Tábua Rúnica |
| Deslizar para os lados | Outras páginas |
| Tocar e segurar um app | Mover, remover, barra inferior, trocar ícone, desinstalar |
| Tocar e segurar um espaço vazio | Ajustes |

## O que conferir no primeiro teste
- [ ] O botão Início volta para o launcher, também depois de reiniciar
- [ ] Gaveta, busca e abertura de apps
- [ ] Adicionar, mover e remover atalhos
- [ ] Cada estilo de ícone e a troca individual
- [ ] Paisagens, foto da galeria e "Aplicar no sistema"
- [ ] Widgets do Android (relógio, calendário, bateria)
- [ ] Lanterna, Wi-Fi e Bluetooth na Tábua Rúnica
- [ ] Instalar/desinstalar um app atualiza a lista

## Limitações
- Os ícones temáticos aparecem dentro do launcher; o Android não permite trocá-los no sistema inteiro.
- A tela inicial traz relógio, calendário e bateria próprios, mas não hospeda widgets de outros apps.
- Não há pastas nem contadores de notificações.

## Estrutura
- `core/` desenho e lógica sem dependência do Android (testáveis no computador)
- `HomeActivity`, `AppDrawer`, `RuneMenu`, `SettingsActivity` telas
- `Apps.kt` lista de apps e geração de ícones; `widgets/` widgets do sistema
- `app/debug.keystore` chave de teste (senha `android`); não use para publicar

## Créditos
Fonte [Cinzel](https://github.com/NDISCOVER/Cinzel), SIL Open Font License 1.1 (`app/src/main/assets/Cinzel-OFL.txt`).
