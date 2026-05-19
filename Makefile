COMPOSE_FILE := infra/docker-compose.yml
COMPOSE := docker compose -f $(COMPOSE_FILE)
SERVICE ?= 

.PHONY: dev-infra run-all run-auth stop test swagger logs db-reset

dev-infra:
	$(COMPOSE) up postgres redis rabbitmq zipkin n8n -d

run-all:
	$(COMPOSE) up --build -d

run-auth:
	mvn spring-boot:run -pl backend/service-auth -am -Dspring-boot.run.profiles=dev

stop:
	$(COMPOSE) down

test:
	mvn test

swagger:
	@echo "Open http://localhost:8080/swagger-ui.html"

logs:
ifdef SERVICE
	$(COMPOSE) logs -f $(SERVICE)
else
	$(COMPOSE) logs -f
endif

db-reset:
	$(COMPOSE) down -v
	$(MAKE) dev-infra
