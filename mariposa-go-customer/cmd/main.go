package main

import (
	"log"

	"github.com/gin-gonic/gin"
	"github.com/mariposa/go-customer/config"
	"github.com/mariposa/go-customer/internal/handler"
	"github.com/mariposa/go-customer/internal/repository"
	"github.com/mariposa/go-customer/internal/service"
)

func main() {
	cfg, err := config.Load()
	if err != nil {
		log.Fatalf("failed to load config: %v", err)
	}

	gin.SetMode(cfg.Server.Mode)

	repo := repository.NewInMemoryCustomerRepository()
	svc := service.NewCustomerService(repo)
	h := handler.NewCustomerHandler(svc)

	r := gin.Default()
	r.SetTrustedProxies(nil)
	h.RegisterRoutes(r)

	log.Printf("starting customer API on :%s", cfg.Server.Port)
	if err := r.Run(":" + cfg.Server.Port); err != nil {
		log.Fatalf("server error: %v", err)
	}
}
