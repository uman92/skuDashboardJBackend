# SKU Validation Service

A Spring Boot application that validates SKU (Stock Keeping Unit) data using Google's Gemini AI API. The service implements comprehensive validation rules to ensure SKU data quality and compliance.

## Features

- **Comprehensive SKU Structure**: Supports realistic SKU data with nested objects for product enrichment, full info, OLIF data, and audit information
- **AI-Powered Validation**: Uses Google Gemini API to validate SKUs against business rules
- **Multiple Validation Rules**: Implements 6 key validation criteria for SKU compliance
- **Batch Processing**: Validates multiple SKUs in a single API call
- **Detailed Results**: Provides specific validation results for each SKU with failed check details
- **Fallback Validation**: Includes local validation logic as a backup when AI service is unavailable

## SKU Data Structure

The service accepts SKUs with the following comprehensive structure:

```json
{
  "skuId": "SKU0001",
  "productEnrichment": {
    "facet_id": "FACET001",
    "facetSection": {
      "transactable": true
    },
    "category": "Electronics",
    "brand": "TechCorp",
    "attributes": {}
  },
  "sku_full_info": {
    "name": "Smartphone X",
    "description": "Latest smartphone model",
    "price": 599.99,
    "currency": "USD",
    "availability": "In Stock",
    "weight": 0.2,
    "dimensions": {
      "length": 15.0,
      "width": 7.5,
      "height": 0.8,
      "unit": "cm"
    },
    "images": ["phone1.jpg", "phone2.jpg"]
  },
  "olifData": {
    "origin": "China",
    "importDate": "2024-01-15",
    "complianceCertifications": ["FCC", "CE"]
  },
  "gtin": "1234567890123",
  "mtep_substitutions_allowed": true,
  "warehouse": "Warehouse A",
  "auditInfo": {
    "createdBy": "admin",
    "createdAt": "2024-01-10T10:00:00Z",
    "lastModifiedBy": "admin",
    "lastModifiedAt": "2024-01-15T14:30:00Z"
  }
}
```

## Validation Rules

The service validates each SKU against the following 6 rules:

1. **Facet ID Presence**: Ensures that the `facet_id` attribute is present in SKU's `productEnrichment`
2. **SKU Full Info**: Ensures that `sku_full_info` is present
3. **OLIF Data**: Ensures that the SKU has `olifData`
4. **GTIN Validation**: Ensures that the SKU has a defined and non-empty `gtin`
5. **MTEP Substitutions**: Ensures that the `mtep_substitutions_allowed` field is populated
6. **Transactability**: Ensures that the SKU is `transactable` in the facet section

## Database Storage

The service automatically stores all validation results in two database tables:

### `validated_skus` Table
Stores successfully validated SKUs with all their details:
- SKU ID and validation metadata
- Product enrichment data (facet_id, category, brand, attributes)
- SKU full information (name, description, price, dimensions, images)
- OLIF data (origin, import date, compliance certifications)
- GTIN and MTEP substitution settings
- Warehouse and audit information
- Validation method used (GEMINI or LOCAL_FALLBACK)
- Validation timestamp

### `failed_skus` Table
Stores failed SKUs with their details and failure reasons:
- All the same fields as validated_skus
- JSON array of **business validation errors only** (technical messages are filtered out)
- Validation method used (GEMINI or LOCAL_FALLBACK)
- Validation timestamp

**Note**: The system automatically filters out technical messages such as:
- Gemini API overload/authentication/rate limit errors
- Fallback validation indicators
- Generic error messages

Only actual business validation failures (e.g., "Missing facet_id", "Empty gtin") are stored in the database.

### Data Persistence
- Results are stored immediately after validation
- Frontend can query stored data for reporting and analysis
- Supports filtering by category, brand, validation method, and more
- Maintains audit trail of all validation attempts

## API Endpoints

### POST /validateSkus
Validates a JSON array of SKUs and returns validation results.

**Request Body**: Array of SKU objects
**Response**: Validation results for each SKU

**Example Response**:
```json
{
  "results": [
    {
      "skuId": "SKU0001",
      "valid": true,
      "failedChecks": []
    },
    {
      "skuId": "SKU0002",
      "valid": false,
      "failedChecks": ["Missing facet_id", "Empty gtin"]
    }
  ],
  "totalCount": 2,
  "validCount": 1,
  "invalidCount": 1
}
```

### GET /api/sku-data/validated
Retrieves all successfully validated SKUs from the database.

### GET /api/sku-data/failed
Retrieves all failed SKUs from the database.

### GET /api/sku-data/statistics
Returns validation statistics including counts by validation method.

### GET /api/sku-data/validated/{skuId}
Retrieves a specific validated SKU by SKU ID.

### GET /api/sku-data/failed/{skuId}
Retrieves a specific failed SKU by SKU ID.

### GET /api/sku-data/exists/{skuId}
Checks if a SKU exists in the database.

### GET /api/sku-data/validated/category/{category}
Retrieves validated SKUs filtered by category.

### GET /api/sku-data/failed/category/{category}
Retrieves failed SKUs filtered by category.

### GET /api/sku-data/validated/method/{method}
Retrieves validated SKUs filtered by validation method (GEMINI or LOCAL_FALLBACK).

### GET /api/sku-data/failed/method/{method}
Retrieves failed SKUs filtered by validation method (GEMINI or LOCAL_FALLBACK).

### GET /sample-skus
Returns sample SKU data for testing purposes.

### GET /
Returns service status information.

## Configuration

The service requires the following configuration in `application.properties`:

```properties
# Gemini API Configuration
gemini.api.key=YOUR_GEMINI_API_KEY
gemini.api.url=https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent
```

## Getting Started

### Prerequisites
- Java 8 or higher
- Maven 3.6+
- Google Gemini API key

### Installation

1. Clone the repository
2. Add your Gemini API key to `src/main/resources/application.properties`
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```

### Testing

Run the test suite:
```bash
mvn test
```

## Example Usage

### Validating SKUs

```bash
curl -X POST http://localhost:8080/validateSkus \
  -H "Content-Type: application/json" \
  -d '[
    {
      "skuId": "SKU0001",
      "productEnrichment": {
        "facet_id": "FACET001",
        "facetSection": {"transactable": true},
        "category": "Electronics",
        "brand": "TechCorp"
      },
      "sku_full_info": {
        "name": "Smartphone",
        "price": 599.99,
        "currency": "USD"
      },
      "olifData": {
        "origin": "China",
        "importDate": "2024-01-15"
      },
      "gtin": "1234567890123",
      "mtep_substitutions_allowed": true,
      "warehouse": "Warehouse A"
    }
  ]'
```

## Architecture

- **Controller Layer**: Handles HTTP requests and responses
- **Service Layer**: Implements business logic and AI integration
- **DTO Layer**: Data transfer objects for API communication
- **AI Integration**: Google Gemini API for intelligent validation
- **Fallback Logic**: Local validation when AI service is unavailable

## Error Handling

The service includes comprehensive error handling:
- API rate limiting and timeout handling
- Graceful fallback to local validation
- Detailed logging for debugging
- Structured error responses

## Performance

- Batch processing for multiple SKUs
- Asynchronous AI API calls
- Efficient JSON parsing and validation
- Configurable timeout settings

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License.
