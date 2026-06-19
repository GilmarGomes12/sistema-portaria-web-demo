# k8s

Manifests Kubernetes para deploy em produção.

## Estrutura planejada

k8s/
├── namespace.yaml
├── backend/
│   ├── deployment.yaml
│   ├── service.yaml
│   └── configmap.yaml
├── frontend/
│   ├── deployment.yaml
│   └── service.yaml
├── postgres/
│   ├── statefulset.yaml
│   └── service.yaml
├── redis/
│   ├── deployment.yaml
│   └── service.yaml
├── minio/
│   ├── statefulset.yaml
│   └── service.yaml
└── ingress.yaml

## Status

> Em planejamento — será implementado após a estabilização da aplicação.
