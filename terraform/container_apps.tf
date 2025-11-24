resource "azurerm_log_analytics_workspace" "logs" {
  name                = "syndic-logs"
  location            = azurerm_resource_group.rg.location
  resource_group_name = azurerm_resource_group.rg.name
  sku                 = "PerGB2018"
  retention_in_days   = 30
}

resource "azurerm_container_app_environment" "env" {
  name                       = "syndic-env"
  location                   = azurerm_resource_group.rg.location
  resource_group_name        = azurerm_resource_group.rg.name
  log_analytics_workspace_id = azurerm_log_analytics_workspace.logs.id
}

# We will define the Container Apps here, but they depend on the images being pushed to ACR first.
# For the initial setup, we can create the environment and registry, then push images, then deploy apps.
