# Credit Scoring API

A production-grade credit scoring API with HMAC authentication, rate limiting, and subscription management.

## Table of Contents
- [Features](#features)
- [Installation](#installation)
- [Usage](#usage)
    - [Authentication](#authentication)
    - [Making Requests](#making-requests)
    - [Rate Limits](#rate-limits)
- [Client SDKs](#client-sdks)
    - [Java SDK](#java-sdk)
    - [Python SDK](#python-sdk)
    - [JavaScript SDK](#javascript-sdk)
- [API Reference](#api-reference)
- [Admin Portal](#admin-portal)
- [Contributing](#contributing)
- [License](#license)

## Features

- **Secure Authentication**: HMAC-based request signing
- **Rate Limiting**: Tier-based rate limits
- **Subscription Management**: Multiple subscription tiers
- **Comprehensive Metrics**: Detailed usage analytics
- **Scalable**: Redis-backed distributed rate limiting
- **Production-Ready**: Docker support, health checks, monitoring

## Installation

### Prerequisites
- Java 17+
- Docker (optional)
- PostgreSQL
- Redis

### Using Docker (Recommended)

```bash
docker-compose up -d
```

This will start:
- PostgreSQL database
- Redis for caching and rate limiting
- Vault for secret management
- The Credit Scoring API

### Manual Installation

1. Clone the repository:
```bash
git clone https://github.com/your-repo/credit-scoring-api.git
cd credit-scoring-api
```

2. Configure the application:
```bash
cp src/main/resources/application.example.yml src/main/resources/application.yml
```

3. Update the configuration in `application.yml` with your database and Redis credentials.

4. Build and run:
```bash
mvn clean package
java -jar target/credit-scoring-api-*.jar
```

## Usage

### Authentication

1. **Get your API keys**:
    - Contact your administrator or use the admin portal to generate API keys
    - You'll receive:
        - `API_KEY` (e.g., `csa_abc123...`)
        - `SECRET_KEY` (used for signing requests)

2. **Signing requests**:
    - All requests must include:
        - `Authorization: Bearer YOUR_API_KEY`
        - `X-Signature: GENERATED_HMAC_SIGNATURE`
        - `X-Timestamp: CURRENT_UNIX_TIMESTAMP`

### Making Requests

#### Calculate Credit Score

**Endpoint**: `POST /api/v1/credit-scoring/calculate`

**Request**:
```json
{
  "userId": "user123",
  "monthlyIncome": 50000,
  "totalDebt": 10000,
  "employmentYears": 3,
  "creditHistoryYears": 5,
  "creditInquiries": 2,
  "missedPayments": 0
}
```

**Successful Response**:
```json
{
  "userId": "user123",
  "creditScore": 750,
  "scoreCategory": "VERY_GOOD",
  "positiveFactors": [
    "Low credit utilization",
    "Long credit history"
  ],
  "negativeFactors": [],
  "timestamp": "2023-10-15T12:00:00Z"
}
```

### Rate Limits

| Tier       | Requests/Hour | Monthly Quota |
|------------|--------------|---------------|
| FREE       | 10           | 100           |
| BASIC      | 100          | 1,000         |
| PREMIUM    | 500          | 10,000        |
| ENTERPRISE | 2,000        | 50,000        |

If you exceed your limits, you'll receive a `429 Too Many Requests` response with headers:
- `X-RateLimit-Remaining`: Remaining requests
- `Retry-After`: Seconds to wait before retrying

## Client SDKs

### Java SDK

#### Installation

Add to your `pom.xml`:
```xml
<dependency>
  <groupId>com.financialapi</groupId>
  <artifactId>credit-scoring-client</artifactId>
  <version>1.0.0</version>
</dependency>
```

#### Usage

```java
import com.financialapi.credit.CreditScoringClient;
import com.financialapi.credit.model.CreditScoreRequest;
import com.financialapi.credit.model.CreditScoreResponse;

public class Main {
    public static void main(String[] args) {
        String apiUrl = "https://api.creditscoring.com";
        String apiKey = "your_api_key";
        String secretKey = "your_secret_key";
        
        CreditScoringClient client = new CreditScoringClient(apiUrl, apiKey, secretKey);
        
        CreditScoreRequest request = CreditScoreRequest.builder()
            .userId("user123")
            .monthlyIncome(50000)
            .totalDebt(10000)
            .employmentYears(3)
            .creditHistoryYears(5)
            .build();
            
        try {
            CreditScoreResponse response = client.calculateCreditScore(request);
            System.out.println("Credit Score: " + response.getCreditScore());
        } catch (CreditScoringException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
```

### Python SDK

#### Installation

```bash
pip install credit-scoring-client
```

#### Usage

```python
from credit_scoring import CreditScoringClient

client = CreditScoringClient(
    api_url="https://api.creditscoring.com",
    api_key="your_api_key",
    secret_key="your_secret_key"
)

request = {
    "userId": "user123",
    "monthlyIncome": 50000,
    "totalDebt": 10000,
    "employmentYears": 3,
    "creditHistoryYears": 5
}

try:
    response = client.calculate_credit_score(request)
    print(f"Credit Score: {response['creditScore']}")
except Exception as e:
    print(f"Error: {str(e)}")
```

### JavaScript SDK

#### Installation

```bash
npm install credit-scoring-client
```

#### Usage

```javascript
const { CreditScoringClient } = require('credit-scoring-client');

const client = new CreditScoringClient({
  apiUrl: 'https://api.creditscoring.com',
  apiKey: 'your_api_key',
  secretKey: 'your_secret_key'
});

const request = {
  userId: 'user123',
  monthlyIncome: 50000,
  totalDebt: 10000,
  employmentYears: 3,
  creditHistoryYears: 5
};

client.calculateCreditScore(request)
  .then(response => {
    console.log(`Credit Score: ${response.creditScore}`);
  })
  .catch(error => {
    console.error(`Error: ${error.message}`);
  });
```

## API Reference

For detailed API documentation, visit the Swagger UI at:
`http://localhost:8080/swagger-ui.html` (when running locally)

Or see the [OpenAPI specification](docs/openapi.yaml)

## Admin Portal

Administrators can access the admin portal at `/api/v1/admin` with JWT authentication.

**Available operations**:
- Manage subscriptions
- Generate API keys
- View usage metrics
- Adjust rate limits

## Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

Distributed under the MIT License. See `LICENSE` for more information.

## Contact
For support or questions, please contact:

Email: nestorabiawuh@gmail.com

LinkedIn: Nestor Abiangang A.