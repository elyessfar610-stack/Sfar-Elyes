import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Navbar } from './navbar';

describe('Navbar', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Navbar],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('should create the navbar', () => {
    const fixture = TestBed.createComponent(Navbar);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should expose a link for every application page', () => {
    const fixture = TestBed.createComponent(Navbar);
    fixture.detectChanges();
    const links = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll('a.nav-item'),
    ).map((link) => link.getAttribute('href'));

    expect(links).toEqual([
      '/entreprises',
      '/equipes',
      '/projets',
      '/projets-detailles',
    ]);
  });

  it('should render the brand and the footer', () => {
    const fixture = TestBed.createComponent(Navbar);
    fixture.detectChanges();
    const text = (fixture.nativeElement as HTMLElement).textContent;
    expect(text).toContain('DevOps');
    expect(text).toContain('Spring Boot + Angular');
  });
});
