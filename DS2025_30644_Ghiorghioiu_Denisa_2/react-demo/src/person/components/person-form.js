import React from 'react';
import validate from "./validators/person-validators";
import Button from "react-bootstrap/Button";
import * as API_USERS from "../api/person-api";
import APIResponseErrorMessage from "../../commons/errorhandling/api-response-error-message";
import { Col, Row, FormGroup, Input, Label } from "reactstrap";

class PersonForm extends React.Component {

    constructor(props) {
        super(props);
        this.reloadHandler = this.props.reloadHandler;

        this.state = {
            errorStatus: 0,
            error: null,
            formIsValid: false,
            formControls: {
                name: {
                    value: '',
                    placeholder: 'What is your name?...',
                    valid: false,
                    touched: false,
                    validationRules: {
                        minLength: 3,
                        isRequired: true
                    }
                },
                email: {
                    value: '',
                    placeholder: 'Email...',
                    valid: false,
                    touched: false,
                    validationRules: {
                        emailValidator: true
                    }
                },
                age: {
                    value: '',
                    placeholder: 'Age...',
                    valid: false,
                    touched: false,
                    validationRules: {
                        isRequired: true
                    }
                },
                address: {   // ✅ ADDED
                    value: '',
                    placeholder: 'City, Street...',
                    valid: false,
                    touched: false,
                    validationRules: {
                        isRequired: true
                    }
                }
            }
        };

        this.handleChange = this.handleChange.bind(this);
        this.handleSubmit = this.handleSubmit.bind(this);
    }

    handleChange(event) {
        const name = event.target.name;
        const value = event.target.value;

        const updatedControls = { ...this.state.formControls };
        const updatedFormElement = { ...updatedControls[name] };

        updatedFormElement.value = value;
        updatedFormElement.touched = true;
        updatedFormElement.valid = validate(value, updatedFormElement.validationRules);
        updatedControls[name] = updatedFormElement;

        let formIsValid = true;
        for (let key in updatedControls) {
            formIsValid = updatedControls[key].valid && formIsValid;
        }

        this.setState({
            formControls: updatedControls,
            formIsValid: formIsValid
        });
    }

    registerPerson(person) {
        return API_USERS.postPerson(person, (result, status, error) => {
            if (result !== null && (status === 200 || status === 201)) {
                console.log("Successfully inserted person with id: " + result);
                this.reloadHandler();
            } else {
                this.setState({
                    errorStatus: status,
                    error: error
                });
            }
        });
    }

    handleSubmit() {
        const person = {
            name: this.state.formControls.name.value,
            email: this.state.formControls.email.value,
            age: this.state.formControls.age.value,
            address: this.state.formControls.address.value  // ✅ send address to backend
        };

        console.log(person);
        this.registerPerson(person);
    }

    render() {
        return (
            <div>
                {/* NAME */}
                <FormGroup id='name'>
                    <Label for='nameField'> Name: </Label>
                    <Input
                        name='name'
                        id='nameField'
                        placeholder={this.state.formControls.name.placeholder}
                        onChange={this.handleChange}
                        value={this.state.formControls.name.value}
                        valid={this.state.formControls.name.valid}
                        required
                    />
                    {this.state.formControls.name.touched && !this.state.formControls.name.valid &&
                        <div className="error-message row">* Name must have at least 3 characters</div>
                    }
                </FormGroup>

                {/* EMAIL */}
                <FormGroup id='email'>
                    <Label for='emailField'> Email: </Label>
                    <Input
                        name='email'
                        id='emailField'
                        placeholder={this.state.formControls.email.placeholder}
                        onChange={this.handleChange}
                        value={this.state.formControls.email.value}
                        valid={this.state.formControls.email.valid}
                        required
                    />
                    {this.state.formControls.email.touched && !this.state.formControls.email.valid &&
                        <div className="error-message">* Email must have a valid format</div>
                    }
                </FormGroup>

                {/* AGE */}
                <FormGroup id='age'>
                    <Label for='ageField'> Age: </Label>
                    <Input
                        name='age'
                        id='ageField'
                        placeholder={this.state.formControls.age.placeholder}
                        min={0} max={100}
                        type="number"
                        onChange={this.handleChange}
                        value={this.state.formControls.age.value}
                        valid={this.state.formControls.age.valid}
                        required
                    />
                </FormGroup>

                {/* ADDRESS ✅ */}
                <FormGroup id='address'>
                    <Label for='addressField'> Address: </Label>
                    <Input
                        name='address'
                        id='addressField'
                        placeholder={this.state.formControls.address.placeholder}
                        onChange={this.handleChange}
                        value={this.state.formControls.address.value}
                        valid={this.state.formControls.address.valid}
                        required
                    />
                </FormGroup>

                {/* SUBMIT */}
                <Row>
                    <Col sm={{ size: '4', offset: 8 }}>
                        <Button type="submit" disabled={!this.state.formIsValid} onClick={this.handleSubmit}>
                            Submit
                        </Button>
                    </Col>
                </Row>

                {this.state.errorStatus > 0 &&
                    <APIResponseErrorMessage errorStatus={this.state.errorStatus} error={this.state.error} />
                }
            </div>
        );
    }
}

export default PersonForm;
