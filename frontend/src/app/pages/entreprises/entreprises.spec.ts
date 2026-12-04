import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { vi } from 'vitest';
import { EntreprisesComponent } from './entreprises';
import { Entreprise } from '../../models/entreprise.model';

describe('EntreprisesComponent', () => {
  const api = 'http://localhost:8080/entreprise';
  let fixture: ComponentFixture<EntreprisesComponent>;
  let component: EntreprisesComponent;
  let httpMock: HttpTestingController;

  const entreprise: Entreprise = {
    id: 1,
    nom: 'Tech Corp',
    adresse: '123 Innovation Street',
  };

  const flushInitialLoad = (data: Entreprise[] = []) => {
    httpMock.expectOne(`${api}/all`).flush(data);
    fixture.detectChanges();
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EntreprisesComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(EntreprisesComponent);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    fixture.detectChanges();
    flushInitialLoad([entreprise]);
  });

  afterEach(() => {
    httpMock.verify();
    vi.restoreAllMocks();
  });

  it('should create and load the entreprises', () => {
    expect(component).toBeTruthy();
    expect(component.entreprises()).toEqual([entreprise]);
    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('Tech Corp');
    expect(text).toContain('123 Innovation Street');
  });

  it('should display an empty state when there is no entreprise', () => {
    component.load();
    httpMock.expectOne(`${api}/all`).flush([]);
    fixture.detectChanges();

    expect(component.entreprises()).toEqual([]);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'Aucune entreprise enregistr',
    );
  });

  it('should open the create form and reset the current entreprise', () => {
    component.openAdd();
    fixture.detectChanges();

    expect(component.showForm()).toBe(true);
    expect(component.editMode()).toBe(false);
    expect(component.current()).toEqual({ nom: '', adresse: '' });
    expect((fixture.nativeElement as HTMLElement).querySelector('.form-card')).toBeTruthy();
  });

  it('should update the current entreprise fields', () => {
    component.update('nom', 'New Name');
    component.update('adresse', 'New Address');

    expect(component.current().nom).toBe('New Name');
    expect(component.current().adresse).toBe('New Address');
  });

  it('should edit an existing entreprise', () => {
    component.edit(entreprise);
    fixture.detectChanges();

    expect(component.showForm()).toBe(true);
    expect(component.editMode()).toBe(true);
    expect(component.current()).toEqual(entreprise);
  });

  it('should cancel the form', () => {
    component.openAdd();
    component.cancel();

    expect(component.showForm()).toBe(false);
  });

  it('should create an entreprise and reload the list', () => {
    component.openAdd();
    component.update('nom', 'Startup Inc');
    component.update('adresse', '456 Main St');
    component.save();

    const createReq = httpMock.expectOne(`${api}/add`);
    expect(createReq.request.method).toBe('POST');
    expect(createReq.request.body.nom).toBe('Startup Inc');
    createReq.flush({ id: 2, nom: 'Startup Inc', adresse: '456 Main St' });

    httpMock.expectOne(`${api}/all`).flush([entreprise]);
    expect(component.showForm()).toBe(false);
  });

  it('should update an entreprise and reload the list', () => {
    component.edit(entreprise);
    component.update('nom', 'Updated Corp');
    component.save();

    const updateReq = httpMock.expectOne(`${api}/update`);
    expect(updateReq.request.method).toBe('PUT');
    expect(updateReq.request.body.nom).toBe('Updated Corp');
    updateReq.flush({ ...entreprise, nom: 'Updated Corp' });

    httpMock.expectOne(`${api}/all`).flush([entreprise]);
  });

  it('should delete an entreprise after confirmation and reload the list', () => {
    component.delete(1);

    expect(window.confirm).toHaveBeenCalled();
    const deleteReq = httpMock.expectOne(`${api}/delete/1`);
    expect(deleteReq.request.method).toBe('DELETE');
    deleteReq.flush(null);

    httpMock.expectOne(`${api}/all`).flush([]);
  });

  it('should not delete an entreprise when the confirmation is cancelled', () => {
    vi.mocked(window.confirm).mockReturnValue(false);

    component.delete(1);

    expect(window.confirm).toHaveBeenCalled();
    httpMock.expectNone(`${api}/delete/1`);
  });
});
