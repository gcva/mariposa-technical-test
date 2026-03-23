package main

import (
	"log"

	"github.com/gin-gonic/gin"
	"github.com/mariposa/go-product/config"
	"github.com/mariposa/go-product/internal/handler"
	"github.com/mariposa/go-product/internal/repository"
	"github.com/mariposa/go-product/internal/service"
)

func main() {
	cfg, err := config.Load()
	if err != nil {
		log.Fatalf("failed to load config: %v", err)
	}

	gin.SetMode(cfg.Server.Mode)

	repo := repository.NewInMemoryProductRepository()
	svc := service.NewProductService(repo)
	h := handler.NewProductHandler(svc)

	r := gin.Default()
	r.SetTrustedProxies(nil)
	h.RegisterRoutes(r)

	log.Printf("starting product API on :%s", cfg.Server.Port)
	if err := r.Run(":" + cfg.Server.Port); err != nil {
		log.Fatalf("server error: %v", err)
	}
}
