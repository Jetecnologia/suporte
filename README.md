# Suporte TV: link sobreposto para Smart TV Android (Aiwa)

App para Android TV / Google TV que abre um link (página web) **por cima de qualquer outro app**:
canal de TV, YouTube, Netflix, tela inicial etc.

## Funções

- **Abrir por cima dos apps**: mostra a página numa janela sobreposta, que fica visível enquanto você usa outros apps.
  - Tamanho: tela cheia, janela grande ou janela pequena no canto superior direito.
  - Modo **Interativo**: o controle remoto navega na página. **VOLTAR** volta uma página e, na página inicial, fecha a sobreposição.
  - Modo **Somente exibir**: a página fica visível, mas o controle continua comandando o app de baixo. Para fechar, abra o Suporte TV e use **Fechar sobreposição**.
- **Abrir em tela cheia**: abre o link como um navegador comum.
- **Iniciar automaticamente** ao ligar a TV (opcional).

## Como gerar o APK

A cada `push` o GitHub Actions compila o app (workflow **Gerar APK**).
Abra a aba **Actions** do repositório, entre na última execução e baixe o artefato **SuporteTV-apk**. Ele vem num `.zip` com o `SuporteTV.apk` dentro.

Para compilar localmente, com o Android SDK instalado: `./gradlew assembleRelease`.

## Instalar na TV Aiwa

1. Na TV: **Configurações → Preferências do dispositivo → Sobre** e clique 7 vezes em **Build** para ativar as Opções do desenvolvedor.
2. Escolha uma forma de instalar:
   - **Pendrive**: copie o `SuporteTV.apk` para o pendrive e abra-o na TV com um gerenciador de arquivos (por exemplo o *File Commander* ou o *X-plore*). Libere "fontes desconhecidas" quando a TV pedir.
   - **ADB pela rede**: ative **Depuração USB** / **Depuração por rede** nas Opções do desenvolvedor e, no computador:
     ```
     adb connect IP_DA_TV:5555
     adb install -r SuporteTV.apk
     ```

## Liberar "Exibir sobre outros apps" (obrigatório para a sobreposição)

No app, use o botão **Permitir exibir sobre outros apps**. Se a TV abrir a tela de configuração, ative o Suporte TV.

**Muitas TVs Android não têm essa tela.** Nesse caso, libere pelo computador uma única vez:

```
adb shell appops set br.com.jetecnologia.suporte SYSTEM_ALERT_WINDOW allow
```

Ao voltar para o app, deve aparecer: *Permissão de sobreposição: liberada ✔*.

## Controle remoto por ADB (opcional)

```
# abrir/atualizar a sobreposição com um link
adb shell am broadcast -n br.com.jetecnologia.suporte/.CommandReceiver -a br.com.jetecnologia.suporte.SHOW --es url "https://exemplo.com.br"

# fechar
adb shell am broadcast -n br.com.jetecnologia.suporte/.CommandReceiver -a br.com.jetecnologia.suporte.HIDE
```

## Observações

- Apps com conteúdo protegido (Netflix, Globoplay etc.) podem deixar o vídeo preto enquanto houver uma janela por cima. Isso é proteção do Android e não tem como contornar.
- O APK é assinado com a chave de debug, próprio para instalar direto na TV, e não para publicar na Play Store.
