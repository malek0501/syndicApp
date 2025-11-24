resource "azurerm_mysql_flexible_server" "db" {
  name                   = "syndic-db-server-malek"
  resource_group_name    = azurerm_resource_group.rg.name
  location               = azurerm_resource_group.rg.location
  administrator_login    = var.sql_admin_login
  administrator_password = var.sql_admin_password
  sku_name               = "B_Standard_B1ms" # Changed to B1ms (Supported)
  version                = "8.0.21"
  zone                   = "2"
  
  # High Availability is not supported for Burstable (B) tier
  # high_availability {
  #   mode = "SameZone"
  # }
  
  storage {
    iops    = 360
    size_gb = 20
  }

  backup_retention_days = 7
}

resource "azurerm_mysql_flexible_database" "syndicdb" {
  name                = "syndicdb"
  resource_group_name = azurerm_resource_group.rg.name
  server_name         = azurerm_mysql_flexible_server.db.name
  charset             = "utf8mb4"
  collation           = "utf8mb4_unicode_ci"
}

# Allow access from Azure Services (like our Container Apps)
resource "azurerm_mysql_flexible_server_firewall_rule" "allow_azure" {
  name                = "allow-azure-services"
  resource_group_name = azurerm_resource_group.rg.name
  server_name         = azurerm_mysql_flexible_server.db.name
  start_ip_address    = "0.0.0.0"
  end_ip_address      = "0.0.0.0"
}
