resource "aws_db_subnet_group" "college_db_subnets" {
  name       = "college-erp-db-subnets-${var.environment}"
  subnet_ids = [aws_subnet.private_a.id, aws_subnet.private_b.id]
}

resource "aws_db_instance" "college_postgres" {
  identifier              = "merugu-college-erp-${var.environment}"
  engine                  = "postgres"
  engine_version          = "16.4"
  instance_class          = "db.t4g.medium"
  allocated_storage       = 50
  max_allocated_storage   = 200
  storage_encrypted       = true
  db_name                 = var.db_name
  username                = var.db_username
  password                = var.db_password
  db_subnet_group_name    = aws_db_subnet_group.college_db_subnets.name
  backup_retention_period = 14
  multi_az                = var.environment == "prod"
  skip_final_snapshot     = var.environment != "prod"
}

resource "aws_s3_bucket" "student_documents" {
  bucket = "merugu-college-documents-${var.environment}"
}

resource "aws_s3_bucket_public_access_block" "student_documents_block" {
  bucket                  = aws_s3_bucket.student_documents.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}

resource "aws_ecs_cluster" "college_cluster" {
  name = "merugu-college-erp-${var.environment}"
}

output "rds_endpoint" {
  value = aws_db_instance.college_postgres.endpoint
}

output "documents_bucket" {
  value = aws_s3_bucket.student_documents.bucket
}

output "ecs_cluster_name" {
  value = aws_ecs_cluster.college_cluster.name
}
