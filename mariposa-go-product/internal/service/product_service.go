package service

import (
	"errors"

	"github.com/mariposa/go-product/internal/domain"
	"github.com/mariposa/go-product/internal/repository"
)

var ErrProductNotFound = errors.New("product not found")

type ProductService interface {
	GetByID(id string) (*domain.Product, error)
}

type productService struct {
	repo repository.ProductRepository
}

func NewProductService(repo repository.ProductRepository) ProductService {
	return &productService{repo: repo}
}

func (s *productService) GetByID(id string) (*domain.Product, error) {
	product, err := s.repo.FindByID(id)
	if err != nil {
		return nil, err
	}
	if product == nil {
		return nil, ErrProductNotFound
	}
	return product, nil
}
