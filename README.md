# Acervo

![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![Licença](https://img.shields.io/badge/Licen%C3%A7a-MIT-blue)

Aplicação Android para explorar obras de arte do **Art Institute of Chicago** através da respetiva API REST pública. Permite consultar uma galeria de obras, abrir a ficha detalhada de cada peça e guardar obras nos favoritos para acesso rápido.

## Índice

- [Pré-requisitos e instalação](#pré-requisitos-e-instalação)
- [Como usar](#como-usar)
- [Contribuição e licença](#contribuição-e-licença)

## Pré-requisitos e instalação

### Dependências necessárias

- **Android Studio** (versão recente com suporte a Kotlin e Jetpack Compose)
- **JDK 17+** (incluído no Android Studio)
- **Android SDK** com API 24+ (emulador ou dispositivo físico com ligação à Internet)

### Instalação e compilação

```bash
git clone https://github.com/Fontes9/Acervo.git
cd Acervo
```

No Windows (PowerShell/CMD):

```powershell
.\gradlew.bat :app:assembleDebug
```

No macOS/Linux:

```bash
./gradlew :app:assembleDebug
```

Em alternativa, abra a pasta `Acervo` no **Android Studio**, aguarde pelo **Gradle Sync** e clique em **Run**.

## Como usar

1. **Explorar o catálogo**: ao abrir a aplicação, são carregadas automaticamente obras da API pública `https://api.artic.edu/api/v1/artworks` com título, autor, data e imagem.
2. **Consultar detalhes**: toque numa obra da lista para ver informações adicionais (técnica/suporte, local de origem, dimensões e linha de crédito).
3. **Gerir favoritos**: adicione ou remova obras nos favoritos e consulte a sua seleção através da barra de navegação inferior.

### Estrutura principal

```text
app/src/main/java/com/upca/acervo/
├── MainActivity.kt               # Ponto de entrada e navegação
├── Helpers.kt                    # Funções auxiliares
├── models/Artwork.kt             # Modelo de obra e parsing JSON
└── ui/
    ├── components/               # Barra superior, barra inferior e ações
    ├── home/                     # Lista, linha, detalhe e ViewModel (OkHttp)
    ├── favorites/                # Ecrã de obras favoritas
    └── theme/                    # Paleta, tipografia e tema
```

## Contribuição e licença

### Contribuição

Contribuições e sugestões de melhoria são bem-vindas:

1. Abra uma *issue* para reportar erros ou propor novas funcionalidades.
2. Faça *fork* do repositório e crie uma *branch* para a sua alteração (`git checkout -b feature/minha-melhoria`).
3. Submeta um *Pull Request* com uma descrição clara das alterações.

### Licença

Este projeto está disponível sob a licença **MIT**. Consulte os termos da licença MIT para mais detalhes.
