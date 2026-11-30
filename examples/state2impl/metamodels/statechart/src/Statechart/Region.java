/**
 */
package Statechart;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Region</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Statechart.Region#getStatechart <em>Statechart</em>}</li>
 *   <li>{@link Statechart.Region#getVertices <em>Vertices</em>}</li>
 *   <li>{@link Statechart.Region#getTransitions <em>Transitions</em>}</li>
 * </ul>
 *
 * @see Statechart.StatechartPackage#getRegion()
 * @model
 * @generated
 */
public interface Region extends NamedElement {
	/**
	 * Returns the value of the '<em><b>Statechart</b></em>' container reference.
	 * It is bidirectional and its opposite is '{@link Statechart.StateMachine#getRegions <em>Regions</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Statechart</em>' container reference.
	 * @see #setStatechart(StateMachine)
	 * @see Statechart.StatechartPackage#getRegion_Statechart()
	 * @see Statechart.StateMachine#getRegions
	 * @model opposite="regions" transient="false"
	 * @generated
	 */
	StateMachine getStatechart();

	/**
	 * Sets the value of the '{@link Statechart.Region#getStatechart <em>Statechart</em>}' container reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Statechart</em>' container reference.
	 * @see #getStatechart()
	 * @generated
	 */
	void setStatechart(StateMachine value);

	/**
	 * Returns the value of the '<em><b>Vertices</b></em>' containment reference list.
	 * The list contents are of type {@link Statechart.Vertex}.
	 * It is bidirectional and its opposite is '{@link Statechart.Vertex#getRegion <em>Region</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Vertices</em>' containment reference list.
	 * @see Statechart.StatechartPackage#getRegion_Vertices()
	 * @see Statechart.Vertex#getRegion
	 * @model opposite="region" containment="true"
	 * @generated
	 */
	EList<Vertex> getVertices();

	/**
	 * Returns the value of the '<em><b>Transitions</b></em>' containment reference list.
	 * The list contents are of type {@link Statechart.Transition}.
	 * It is bidirectional and its opposite is '{@link Statechart.Transition#getRegion <em>Region</em>}'.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Transitions</em>' containment reference list.
	 * @see Statechart.StatechartPackage#getRegion_Transitions()
	 * @see Statechart.Transition#getRegion
	 * @model opposite="region" containment="true"
	 * @generated
	 */
	EList<Transition> getTransitions();

} // Region
