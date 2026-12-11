# Taller de Estrategia de Pruebas (`arq-pruebas-lab`)

Proyecto Spring Boot (Java 17, Maven) con los 3 ejercicios del taller **ISWZ2202 - Diseño y Arquitectura de Software**:

- **Ejercicio A (`com.example.arqpruebaslab.commission`)**: Pruebas unitarias con JUnit + Mockito (`CommissionService`, `CommissionAuditPort`, `CommissionServiceTest`) y Mutation Testing con PIT.
- **Ejercicio B (`com.example.arqpruebaslab.transaction`)**: Pruebas de integración JPA con `@DataJpaTest` y PostgreSQL via Testcontainers (`Transaction`, `TransactionRepository`, `TransactionRepositoryIT`).
- **Ejercicio C (`com.example.arqpruebaslab.payments`)**: Pruebas de contrato consumer con Pact (`PaymentAuthorizeContractTest`, genera contrato en `target/pacts/`) y stubbing HTTP con WireMock (`PaymentAuthorizeWireMockTest`).

## Requisitos previos

- Java 17
- Docker (requerido únicamente para pruebas con Testcontainers como `TransactionRepositoryIT`)

## Comandos de ejecución (Windows PowerShell)

### 1. Ejecutar pruebas unitarias, contratos Pact y WireMock

```powershell
.\mvnw.cmd test
```

*(Si Docker no está iniciado y deseas omitir `ArqPruebasLabApplicationTests`, puedes ejecutar los tests de los ejercicios A y C directamente:)*

```powershell
.\mvnw.cmd test "-Dtest=CommissionServiceTest,PaymentAuthorizeContractTest,PaymentAuthorizeWireMockTest"
```

### 2. Ejecutar Mutation Testing con PIT (Ejercicio A)

```powershell
.\mvnw.cmd test-compile org.pitest:pitest-maven:mutationCoverage
```

El reporte HTML se genera en `target/pit-reports/`.

### 3. Ejecutar pruebas de integración con Testcontainers (Ejercicio B, requiere Docker activo)

```powershell
.\mvnw.cmd test "-Dtest=TransactionRepositoryIT"
```

### 4. Artefactos generados

- Contrato Pact JSON: `target/pacts/checkout-service-payments-service.json`
- Reporte de mutaciones PIT: `target/pit-reports/`
