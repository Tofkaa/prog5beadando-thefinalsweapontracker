import {HttpErrorResponse} from '@angular/common/http';
import {Component, signal} from '@angular/core';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';
import {finalize, Observable} from 'rxjs';
import {AccountService} from '../../core/services/account.service';

@Component({
  selector: 'app-account',
  imports: [RouterLink],
  templateUrl: './account.component.html',
})
export class AccountComponent {
  readonly registering: boolean;
  readonly registered: boolean;
  readonly returnTo: string;
  readonly busy = signal(false);
  readonly error = signal('');

  constructor(private readonly accountService: AccountService, route: ActivatedRoute, private readonly router: Router) {
    this.registering = route.snapshot.data['registering'] === true;
    this.registered = route.snapshot.queryParamMap.get('registered') === '1';
    const target = route.snapshot.queryParamMap.get('returnTo');
    this.returnTo = target?.startsWith('/compare?') || target === '/saved' ? target : '/';
  }

  submit(event: Event, username: string, password: string): void {
    event.preventDefault();
    if (this.busy()) {
      return;
    }

    this.error.set('');
    this.busy.set(true);
    const request: Observable<unknown> = this.registering
      ? this.accountService.register(username, password)
      : this.accountService.login(username, password);

    request.pipe(finalize(() => this.busy.set(false))).subscribe({
      next: () => {
        if (this.registering) {
          void this.router.navigate(['/login'], {queryParams: {returnTo: this.returnTo, registered: '1'}});
        } else {
          void this.router.navigateByUrl(this.returnTo);
        }
      },
      error: (response: HttpErrorResponse) => this.error.set(response.status === 401
        ? 'The username or password is incorrect.'
        : response.error?.detail ?? 'The request could not be completed.'),
    });
  }
}
