package repository

import "github.com/mariposa/go-product/internal/domain"

type ProductRepository interface {
	FindByID(id string) (*domain.Product, error)
}

type inMemoryProductRepository struct {
	data map[string]*domain.Product
}

func NewInMemoryProductRepository() ProductRepository {
	return &inMemoryProductRepository{
		data: map[string]*domain.Product{
			"product-1": {ID: "product-1", Name: "Laptop Pro", Description: "High-performance laptop", Price: 1299.99},
			"product-2": {ID: "product-2", Name: "Wireless Mouse", Description: "Ergonomic wireless mouse", Price: 29.99},
			"product-3": {ID: "product-3", Name: "Mechanical Keyboard", Description: "Tactile mechanical keyboard", Price: 89.99},
		},
	}
}

func (r *inMemoryProductRepository) FindByID(id string) (*domain.Product, error) {
	product, ok := r.data[id]
	if !ok {
		return nil, nil
	}
	return product, nil
}
