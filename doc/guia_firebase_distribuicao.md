# Guia Prático: Firebase e Distribuição (Buriti Print)

Este guia descreve os passos necessários para configurar o projeto Firebase **`buriti-app-6ec07`** (`com.buriti.app`) e distribuir o aplicativo para os celulares da equipe.

> **Aviso importante sobre o `applicationId`:**
> O `applicationId` do módulo Android foi ajustado para `com.buriti.app` para corresponder exatamente ao `google-services.json` do projeto `buriti-app-6ec07`. Os pacotes Kotlin internos (`br.com.grafica.calculadora.*`) permanecem inalterados.

---

## Passo 1: Ativar Authentication (E-mail/Senha)

1. Acesse o [Firebase Console](https://console.firebase.google.com/) e selecione o projeto **`buriti-app-6ec07`**.
2. No menu lateral, clique em **Build → Authentication** (ou **Autenticação**).
3. Clique em **Começar** (se ainda não estiver ativado).
4. Na aba **Sign-in method** (Método de login), clique em **E-mail/senha**.
5. Ative a opção **E-mail/senha** e clique em **Salvar**.
6. *(Opcional)* Na aba **Users** (Usuários), você já pode cadastrar os 2 e-mails/senhas dos celulares ou criar as contas diretamente pelo próprio app.

---

## Passo 2: Criar o Cloud Firestore e publicar as regras

1. No menu lateral do Firebase Console, clique em **Build → Firestore Database**.
2. Clique em **Criar banco de dados**.
3. Escolha a localização (ex.: `southamerica-east1` para São Paulo) e inicie em **modo de produção**.
4. Após criar, acesse a aba **Regras** (Rules).
5. Copie o conteúdo do arquivo `firestore.rules` (na raiz deste repositório) e cole no editor de regras do console.
6. Clique em **Publicar**.

---

## Passo 3: Ativar App Distribution e criar o grupo `equipe-atelie`

1. No menu lateral, clique em **Release & Monitor → App Distribution**.
2. Clique em **Começar** (se solicitado).
3. Acesse a aba **Testadores e grupos** (Testers & Groups).
4. Clique em **Adicionar grupo** e crie o grupo com o nome exato:
   ```text
   equipe-atelie
   ```
5. Adicione os **2 e-mails** dos celulares da equipe dentro do grupo `equipe-atelie`.

---

## Passo 4: Gerar o APK e enviar pelo Gradle

No terminal, na raiz do projeto (`C:\Users\malaq\orca\workspaces\calculadora\main`), execute:

- **Para enviar a versão Release (recomendado para uso diário):**
  ```powershell
  .\gradlew.bat :androidApp:assembleRelease :androidApp:appDistributionUploadRelease
  ```

- **Para enviar a versão Debug (caso queira testar antes):**
  ```powershell
  .\gradlew.bat :androidApp:assembleDebug :androidApp:appDistributionUploadDebug
  ```

---

## Passo 5: Instalar nos 2 celulares e preservar dados locais

1. Nos 2 celulares Android, abra o e-mail de convite enviado pelo Firebase App Distribution e siga as instruções para instalar o **Firebase App Tester** (ou baixe diretamente pelo link do convite).
2. Pelo **Firebase App Tester**, faça login com o e-mail cadastrado no grupo `equipe-atelie` e instale o **Buriti Print**.
3. **Importante sobre atualizações futuras:**
   - Mantenha sempre a mesma keystore configurada em `keystore.properties` ao gerar novas versões Release.
   - Se a assinatura mudar, o Android exigirá desinstalar o app anterior para instalar o novo, o que apaga o banco de dados local (Room) que ainda não tiver sido sincronizado.
