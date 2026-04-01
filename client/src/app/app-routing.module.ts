import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './login/login.component';
import { RegistrationComponent } from './registration/registration.component';
import { AddcargoComponent } from './addcargo/addcargo.component';
import { DashbaordComponent } from './dashbaord/dashbaord.component';
import { AssginCargoComponent } from './assgin-cargo/assgin-cargo.component';
import { ViewcargostatusComponent } from './viewcargostatus/viewcargostatus.component';


const routes: Routes = [

  { path: 'login', component: LoginComponent },
  { path: 'registration', component: RegistrationComponent },
  // User Dashboard
  {
    path: 'dashboard',
    component: DashbaordComponent,
    children: [
      { path: 'home', component: DashbaordComponent },
      { path: 'add-cargo', component: AddcargoComponent },
      { path: 'assign-cargo', component: AssginCargoComponent },
      { path: 'update-status', component: AssginCargoComponent }
    ]
  },
  
  { path: 'addcargo', component: AddcargoComponent },
  { path: 'asgin-cargo', component: AssginCargoComponent },
  { path: 'viewcargostatus', component: ViewcargostatusComponent },
  { path: '**', redirectTo: '', pathMatch: 'full' },

];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}