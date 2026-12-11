
# DevTrack Kubernetes Setup

## Prerequisites
- Docker Desktop
- kubectl
- kind
- Docker image `devtrack:latest`

## 1. Create the Kubernetes cluster

kind create cluster --name devtrack

## 2. Load the backend image

kind load docker-image devtrack:latest --name devtrack

## 3. Create PostgreSQL Secret

kubectl create secret generic postgres-secret `
  --from-literal=POSTGRES_USER=devtrack `
  --from-literal=POSTGRES_PASSWORD=YOUR_POSTGRES_PASSWORD `
  --from-literal=POSTGRES_DB=devtrack

## 4. Create backend Secret

kubectl create secret generic backend-secret `
  --from-literal=JWT_SECRET=YOUR_BASE64_JWT_SECRET `
  --from-literal=GITHUB_WEBHOOK_SECRET=YOUR_WEBHOOK_SECRET

JWT_SECRET must be Base64-encoded and decode to at least 32 bytes.

## 5. Deploy PostgreSQL

kubectl apply -f k8s/postgres.yaml

## 6. Deploy backend

kubectl apply -f k8s/backend-deployment.yaml

## 7. Deploy backend Service

kubectl apply -f k8s/backend-service.yaml

## 8. Check resources

kubectl get pods
kubectl get deployments
kubectl get services

## 9. Access the API

kubectl port-forward service/devtrack-backend-service 8080:8080

Open http://localhost:8080/
