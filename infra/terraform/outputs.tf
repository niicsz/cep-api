output "ecr_repository_url" {
  value       = aws_ecr_repository.api_repo.repository_url
  description = "The URL of the ECR repository"
}

output "docdb_endpoint" {
  value       = aws_docdb_cluster.docdb.endpoint
  description = "The endpoint of the DocumentDB cluster"
}
