package repository

import "github.com/mariposa/go-customer/internal/domain"

type CustomerRepository interface {
	FindByID(id string) (*domain.Customer, error)
}

type inMemoryCustomerRepository struct {
	data map[string]*domain.Customer
}

func NewInMemoryCustomerRepository() CustomerRepository {
	return &inMemoryCustomerRepository{
		data: map[string]*domain.Customer{
			"customer-1": {ID: "customer-1", Name: "Alice", Email: "alice@example.com", Phone: "555-0001", Active: true},
			"customer-2": {ID: "customer-2", Name: "Bob", Email: "bob@example.com", Phone: "555-0002", Active: false},
		},
	}
}

func (r *inMemoryCustomerRepository) FindByID(id string) (*domain.Customer, error) {
	customer, ok := r.data[id]
	if !ok {
		return nil, nil
	}
	return customer, nil
}
