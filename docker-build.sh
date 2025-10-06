#!/bin/bash

# Movies API Docker Build Script
# This script helps build and manage the Docker containers for the Movies API

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Functions
print_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Default values
IMAGE_NAME="movies-api"
TAG="latest"
COMPOSE_FILE="docker-compose.yml"

# Help function
show_help() {
    echo "Movies API Docker Management Script"
    echo ""
    echo "Usage: $0 [COMMAND] [OPTIONS]"
    echo ""
    echo "Commands:"
    echo "  build       Build the Docker image"
    echo "  up          Start services with docker-compose"
    echo "  down        Stop services with docker-compose"
    echo "  logs        Show logs from services"
    echo "  clean       Clean up Docker resources"
    echo "  help        Show this help message"
    echo ""
    echo "Options:"
    echo "  -t, --tag TAG       Set image tag (default: latest)"
    echo "  -n, --name NAME     Set image name (default: movies-api)"
    echo "  --admin             Include pgAdmin service"
    echo ""
    echo "Examples:"
    echo "  $0 build -t v1.0.0"
    echo "  $0 up --admin"
    echo "  $0 logs movies-api"
}

# Build Docker image
build_image() {
    print_info "Building Docker image: ${IMAGE_NAME}:${TAG}"
    
    if docker build -t "${IMAGE_NAME}:${TAG}" .; then
        print_success "Docker image built successfully: ${IMAGE_NAME}:${TAG}"
        
        # Show image size
        SIZE=$(docker images "${IMAGE_NAME}:${TAG}" --format "table {{.Size}}" | tail -n 1)
        print_info "Image size: ${SIZE}"
    else
        print_error "Failed to build Docker image"
        exit 1
    fi
}

# Start services
start_services() {
    local compose_args=""
    
    if [[ "$INCLUDE_ADMIN" == "true" ]]; then
        compose_args="--profile admin"
    fi
    
    print_info "Starting services with docker-compose..."
    
    if docker-compose ${compose_args} up -d; then
        print_success "Services started successfully"
        print_info "Application will be available at: http://localhost:8080"
        
        if [[ "$INCLUDE_ADMIN" == "true" ]]; then
            print_info "pgAdmin will be available at: http://localhost:5050"
        fi
        
        print_info "Use '$0 logs' to view application logs"
    else
        print_error "Failed to start services"
        exit 1
    fi
}

# Stop services
stop_services() {
    print_info "Stopping services..."
    
    if docker-compose down; then
        print_success "Services stopped successfully"
    else
        print_error "Failed to stop services"
        exit 1
    fi
}

# Show logs
show_logs() {
    local service="$1"
    
    if [[ -n "$service" ]]; then
        print_info "Showing logs for service: $service"
        docker-compose logs -f "$service"
    else
        print_info "Showing logs for all services"
        docker-compose logs -f
    fi
}

# Clean up Docker resources
clean_resources() {
    print_warning "This will remove all stopped containers, unused networks, and dangling images"
    read -p "Are you sure? (y/N): " -n 1 -r
    echo
    
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        print_info "Cleaning up Docker resources..."
        
        # Stop and remove containers
        docker-compose down --remove-orphans
        
        # Remove unused resources
        docker system prune -f
        
        print_success "Cleanup completed"
    else
        print_info "Cleanup cancelled"
    fi
}

# Parse command line arguments
COMMAND=""
INCLUDE_ADMIN="false"

while [[ $# -gt 0 ]]; do
    case $1 in
        build|up|down|logs|clean|help)
            COMMAND="$1"
            shift
            ;;
        -t|--tag)
            TAG="$2"
            shift 2
            ;;
        -n|--name)
            IMAGE_NAME="$2"
            shift 2
            ;;
        --admin)
            INCLUDE_ADMIN="true"
            shift
            ;;
        -h|--help)
            show_help
            exit 0
            ;;
        *)
            if [[ "$COMMAND" == "logs" && -z "$2" ]]; then
                # This is a service name for logs command
                show_logs "$1"
                exit 0
            else
                print_error "Unknown option: $1"
                show_help
                exit 1
            fi
            ;;
    esac
done

# Execute command
case $COMMAND in
    build)
        build_image
        ;;
    up)
        start_services
        ;;
    down)
        stop_services
        ;;
    logs)
        show_logs
        ;;
    clean)
        clean_resources
        ;;
    help|"")
        show_help
        ;;
    *)
        print_error "Unknown command: $COMMAND"
        show_help
        exit 1
        ;;
esac
