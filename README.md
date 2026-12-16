# Controle de Licenças de Software

Aplicação web para cadastrar licenças de software e acompanhar o uso e o custo delas.

- **Backend:** Java, Spring Boot, Spring Data JPA, Bean Validation e H2
- **Frontend:** React com Vite

## Como executar

É preciso ter o Java 17 ou superior e o Node.js 20.19 ou superior. O Maven não precisa estar instalado.

Backend, em `http://localhost:8080`:

```bash
cd backend
./mvnw spring-boot:run
```

Frontend, em outro terminal, em `http://localhost:5173`:

```bash
cd frontend
npm install
npm run dev
```

No Windows, use `.\mvnw.cmd` no lugar de `./mvnw`. Para rodar os testes do backend: `./mvnw test`.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/licencas` | Cria uma licença (201) |
| GET | `/licencas` | Lista as licenças |
| GET | `/licencas?nome=zo` | Busca por parte do nome, sem diferenciar maiúsculas |
| GET | `/licencas/{id}` | Busca por id |
| PUT | `/licencas/{id}` | Atualiza uma licença |
| DELETE | `/licencas/{id}` | Exclui uma licença (204) |
| GET | `/dashboard` | Retorna os indicadores |

Exemplo de corpo para `POST` e `PUT`:

```json
{ "nomeSoftware": "Zoom", "quantidadeContratada": 100, "quantidadeUtilizada": 50, "valorMensal": 2500 }
```

Os erros devolvem `{ "mensagem": "...", "campos": { "campo": "motivo" } }`, com `campos` só quando
há falha de validação. Dados inválidos retornam 400 e id inexistente retorna 404.

## Estrutura do backend

| Pacote | Responsabilidade |
|---|---|
| `controller` | Recebe as requisições HTTP |
| `service` | Regras de negócio e cálculos do dashboard |
| `repository` | Acesso ao banco com Spring Data JPA |
| `entity` | A classe `Licenca`, mapeada para a tabela |
| `dto` | Formatos de entrada (`LicencaRequest`) e de saída (`DashboardResponse`) |
| `exception` | Exceção de 404 e tratamento global de erros |
| `config` | CORS para o frontend |

## Observações

- A quantidade utilizada não pode ser maior que a contratada. Essa regra não estava no enunciado.
- O banco fica em memória: ao reiniciar o backend, voltam as 3 licenças de exemplo.
- A API não tem autenticação, pois o projeto foi feito para rodar localmente.
