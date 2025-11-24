variable "resource_group_name" {
  default = "syndic-rg"
}

variable "location" {
  default = "Sweden Central"
}

variable "acr_name" {
  default = "syndicregistrymalek" # Must be globally unique
}

variable "sql_admin_login" {
  default = "syndicadmin"
}

variable "sql_admin_password" {
  sensitive = true
  default   = "Chbik789!" # Strong password required by Azure
}
