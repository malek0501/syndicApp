resource "azurerm_container_app" "backend" {
  name                         = "syndic-back"
  container_app_environment_id = azurerm_container_app_environment.env.id
  resource_group_name          = azurerm_resource_group.rg.name
  revision_mode                = "Single"

  secret {
    name  = "acr-password"
    value = azurerm_container_registry.acr.admin_password
  }

  template {
    container {
      name   = "syndic-back"
      image  = "${azurerm_container_registry.acr.login_server}/syndic-back:latest"
      cpu    = 0.5
      memory = "1.0Gi"

      env {
        name  = "SPRING_DATASOURCE_URL"
        value = "jdbc:mysql://${azurerm_mysql_flexible_server.db.fqdn}:3306/syndicdb?serverTimezone=UTC&useSSL=true&requireSSL=false"
      }
      env {
        name  = "SPRING_DATASOURCE_USERNAME"
        value = var.sql_admin_login
      }
      env {
        name  = "SPRING_DATASOURCE_PASSWORD"
        value = var.sql_admin_password
      }
    }
  }

  ingress {
    allow_insecure_connections = false
    external_enabled           = true
    target_port                = 8080
    traffic_weight {
      percentage = 100
      latest_revision = true
    }
  }

  registry {
    server               = azurerm_container_registry.acr.login_server
    username             = azurerm_container_registry.acr.admin_username
    password_secret_name = "acr-password"
  }
}

resource "azurerm_container_app" "frontend" {
  name                         = "syndic-front"
  container_app_environment_id = azurerm_container_app_environment.env.id
  resource_group_name          = azurerm_resource_group.rg.name
  revision_mode                = "Single"

  secret {
    name  = "acr-password"
    value = azurerm_container_registry.acr.admin_password
  }

  template {
    container {
      name   = "syndic-front"
      image  = "${azurerm_container_registry.acr.login_server}/syndic-front:latest"
      cpu    = 0.25
      memory = "0.5Gi"

      env {
        name  = "BACKEND_URL"
        value = "https://${azurerm_container_app.backend.ingress[0].fqdn}"
      }
    }
  }

  ingress {
    allow_insecure_connections = false
    external_enabled           = true
    target_port                = 80
    traffic_weight {
      percentage = 100
      latest_revision = true
    }
  }

  registry {
    server               = azurerm_container_registry.acr.login_server
    username             = azurerm_container_registry.acr.admin_username
    password_secret_name = "acr-password"
  }
}
