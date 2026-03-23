package handler

import (
	"encoding/json"
	"errors"
	"net/http"
	"net/http/httptest"
	"testing"

	"github.com/gin-gonic/gin"
	"github.com/mariposa/go-product/internal/domain"
	"github.com/mariposa/go-product/internal/service"
)

type mockProductService struct {
	product *domain.Product
	err     error
}

func (m *mockProductService) GetByID(_ string) (*domain.Product, error) {
	return m.product, m.err
}

func setupRouter(svc service.ProductService) *gin.Engine {
	gin.SetMode(gin.TestMode)
	r := gin.New()
	NewProductHandler(svc).RegisterRoutes(r)
	return r
}

func TestGetProduct_OK(t *testing.T) {
	product := &domain.Product{ID: "product-1", Name: "Laptop Pro", Description: "High-performance laptop", Price: 1299.99}
	r := setupRouter(&mockProductService{product: product})

	w := httptest.NewRecorder()
	r.ServeHTTP(w, httptest.NewRequest(http.MethodGet, "/products/product-1", nil))

	if w.Code != http.StatusOK {
		t.Fatalf("expected 200, got %d", w.Code)
	}

	var got domain.Product
	if err := json.Unmarshal(w.Body.Bytes(), &got); err != nil {
		t.Fatalf("failed to decode response: %v", err)
	}
	if got.ID != product.ID || got.Name != product.Name || got.Price != product.Price {
		t.Errorf("unexpected response body: %+v", got)
	}
}

func TestGetProduct_NotFound(t *testing.T) {
	r := setupRouter(&mockProductService{err: service.ErrProductNotFound})

	w := httptest.NewRecorder()
	r.ServeHTTP(w, httptest.NewRequest(http.MethodGet, "/products/product-99", nil))

	if w.Code != http.StatusNotFound {
		t.Fatalf("expected 404, got %d", w.Code)
	}
}

func TestGetProduct_InternalError(t *testing.T) {
	r := setupRouter(&mockProductService{err: errors.New("unexpected failure")})

	w := httptest.NewRecorder()
	r.ServeHTTP(w, httptest.NewRequest(http.MethodGet, "/products/product-1", nil))

	if w.Code != http.StatusInternalServerError {
		t.Fatalf("expected 500, got %d", w.Code)
	}
}
