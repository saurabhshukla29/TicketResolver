import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AuthConfig } from './auth-config';

describe('AuthConfig', () => {
  let component: AuthConfig;
  let fixture: ComponentFixture<AuthConfig>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AuthConfig],
    }).compileComponents();

    fixture = TestBed.createComponent(AuthConfig);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
