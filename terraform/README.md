# Guide de Déploiement Azure avec Terraform

Ce guide explique comment déployer l'application Syndic (Frontend + Backend + Base de données) sur Azure en utilisant Terraform.

## Prérequis

1.  **Compte Azure** : Vous devez avoir un abonnement Azure actif.
2.  **Azure CLI** : Installé et configuré (`az login`).
3.  **Terraform** : Installé sur votre machine.
4.  **Docker** : Pour construire et pousser les images (si nécessaire manuellement, bien que Terraform puisse gérer certaines parties ou que vous utilisiez un pipeline CI/CD).

## Structure de l'Infrastructure

Le code Terraform déploie les ressources suivantes :
*   **Resource Group** : `syndic-rg`
*   **Azure Container Registry (ACR)** : Pour stocker les images Docker (`syndicregistrymalek`).
*   **Azure Database for MySQL (Flexible Server)** : Base de données pour le backend.
*   **Azure Container Apps Environment** : Environnement géré pour les conteneurs.
*   **Container App (Backend)** : L'API Spring Boot.
*   **Container App (Frontend)** : L'application Angular servie par Nginx.

## Étapes de Déploiement

### 1. Initialisation
Placez-vous dans le dossier `terraform` :
```bash
cd terraform
terraform init
```

### 2. Planification
Vérifiez les ressources qui seront créées :
```bash
terraform plan
```

### 3. Application (Déploiement)
Lancez le déploiement. Cette étape peut prendre 15 à 20 minutes (notamment pour la base de données).
```bash
terraform apply -auto-approve
```

### 4. Configuration Post-Déploiement (Important)

Une fois l'infrastructure créée, vous devez construire et pousser les images Docker vers l'ACR créé.

**Connexion à l'ACR :**
```bash
az acr login --name syndicregistrymalek
```

**Build & Push Backend :**
```bash
cd ../syndic-appBack
docker build -t syndicregistrymalek.azurecr.io/syndic-back:latest .
docker push syndicregistrymalek.azurecr.io/syndic-back:latest
```

**Build & Push Frontend :**
```bash
cd ../syndic-appFront
docker build -t syndicregistrymalek.azurecr.io/syndic-front:latest .
docker push syndicregistrymalek.azurecr.io/syndic-front:latest
```

**Redémarrage des Apps :**
Mettez à jour les conteneurs pour qu'ils récupèrent les nouvelles images :
```bash
az containerapp update --name syndic-back --resource-group syndic-rg --image syndicregistrymalek.azurecr.io/syndic-back:latest
az containerapp update --name syndic-front --resource-group syndic-rg --image syndicregistrymalek.azurecr.io/syndic-front:latest
```

### 5. Accès à l'Application
Une fois déployé, Terraform affichera les URLs (ou vous pouvez les trouver dans le portail Azure) :
*   Frontend : `https://syndic-front.<region>.azurecontainerapps.io`
*   Backend : `https://syndic-back.<region>.azurecontainerapps.io`

## Nettoyage (Destruction)
Pour supprimer toutes les ressources créées et éviter des frais :
```bash
terraform destroy -auto-approve
```
