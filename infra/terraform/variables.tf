variable "aws_region" {
  type    = string
  default = "ap-south-1"
}

variable "environment" {
  type    = string
  default = "prod"
}

variable "db_name" {
  type    = string
  default = "merugu_college_erp"
}

variable "db_username" {
  type    = string
  default = "college_admin"
}

variable "db_password" {
  type      = string
  sensitive = true
}

variable "jwt_secret" {
  type      = string
  sensitive = true
}

variable "payment_webhook_secret" {
  type      = string
  sensitive = true
}
