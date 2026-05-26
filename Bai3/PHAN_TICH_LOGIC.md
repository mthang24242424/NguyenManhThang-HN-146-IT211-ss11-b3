# Phan tich logic ShoppingCartService

## Kich ban phuc tap

Nguoi dung A them san pham X vao gio hang voi so luong 5. Tai thoi diem nay ton kho cua X la 8, nen yeu cau hop le va gio hang cua A duoc luu voi `CartItem(productId = X, quantity = 5)`.

Ngay sau do, nguoi dung B dat mua thanh cong 3 san pham X. Ton kho hien tai cua X giam tu 8 xuong 5. Du lieu gio hang cua A van dang giu so luong 5, nhung ton kho san pham da thay doi trong `ProductRepository`.

Tiep theo, nguoi dung A cap nhat so luong san pham X trong gio len 7. Tai thoi diem nay, `ShoppingCartService` phai doc lai san pham tu `ProductRepository` va kiem tra theo ton kho moi nhat. Vi ton kho chi con 5, viec cap nhat len 7 phai bi tu choi bang loi ro rang, vi du `IllegalArgumentException("Not enough stock for product X")`, va khong duoc goi `cartRepository.save()`.

## Cac diem co the gay loi

1. Neu service chi kiem tra ton kho tai thoi diem them vao gio, gio hang cua A co the duoc cap nhat len 7 du san pham chi con 5. Dieu nay lam nguoi dung thay co the thanh toan nhung den buoc dat hang lai that bai.

2. Neu service cong don so luong khi them lai san pham nhung chi kiem tra so luong moi them, gio hang co the vuot ton kho. Vi du gio da co 5, them tiep 3, service phai kiem tra tong 8 chu khong chi kiem tra 3.

3. Neu service cho phep so luong bang 0 hoac am, gio hang co the bi sai nghia vu nghiep vu. So luong 0 nen duoc xu ly bang thao tac xoa rieng, khong nen la cap nhat so luong.

4. Neu service tinh tong tien dua tren gia da luu trong `CartItem`, nguoi dung co the thanh toan sai gia khi gia niem yet thay doi. Tong tien can lay gia hien hanh tu `ProductRepository` tai thoi diem tinh.

5. Neu san pham da bi xoa khoi he thong nhung van con trong gio, thao tac xoa khoi gio khong nen phu thuoc vao `productRepository.findById()`. Nguoi dung phai co the don dep gio hang cua minh ngay ca khi san pham khong con ton tai.

6. Neu service luu gio hang sau khi validate that bai, du lieu gio co the bi thay doi mot phan. Cac unhappy path can dam bao khong goi `cartRepository.save()`.

7. Trong moi truong nhieu nguoi dung, ton kho co the thay doi giua luc doc gio hang va luc luu. Service can validate bang ton kho hien hanh truoc khi luu; voi he thong that, buoc dat hang cuoi cung can co transaction/lock hoac optimistic locking de tranh oversell.

## Ngoai le va hanh vi khong mong muon neu thiet ke/test khong ky

- Cap nhat gio thanh cong du ton kho khong du.
- Them san pham vao gio that bai voi thong bao chung chung, khong ro san pham het hang hay khong ton tai.
- Gio hang bi luu voi so luong 0/am.
- Xoa san pham da ngung kinh doanh that bai vi service bat buoc tim thay product.
- Tong tien hien thi khac tong tien khi checkout do dung gia cu.
- Repository `save()` bi goi trong cac luong loi, lam du lieu gio hang bi sua ngoai y muon.
