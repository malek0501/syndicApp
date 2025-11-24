# resource "azurerm_mysql_flexible_server_firewall_rule" "allow_local" {
#   name                = "allow-local-ip"
#   resource_group_name = azurerm_resource_group.rg.name
#   server_name         = azurerm_mysql_flexible_server.db.name
#   start_ip_address    = "0.0.0.0"
#   end_ip_address      = "0.0.0.0"
# }
